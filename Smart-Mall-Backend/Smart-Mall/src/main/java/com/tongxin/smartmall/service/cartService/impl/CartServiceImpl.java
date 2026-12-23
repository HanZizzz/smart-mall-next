package com.tongxin.smartmall.service.cartService.impl;

import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.domain.entity.Cart;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductSku;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.bo.cart.CartAddBo;
import com.tongxin.smartmall.domain.bo.cart.CartUpdateBo;
import com.tongxin.smartmall.domain.vo.cart.CartVo;
import com.tongxin.smartmall.mapper.cartMapper.CartRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.service.cartService.CartService;
import com.tongxin.smartmall.service.product.ProductSkuService;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.utils.ApplicationContextProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Title: CartServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.cartService.impl
 * @Date: 2026/3/7 10:00
 * @Description: 购物车Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final AuthRepository authRepository;
    private final ProductSkuService productSkuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Cart addToCart(CartAddBo cartAddBo) {
        log.info("添加商品到购物车, userId: {}, productId: {}, quantity: {}",
                cartAddBo.getUserId(), cartAddBo.getProductId(), cartAddBo.getQuantity());

        // 检查用户是否存在
        User user = authRepository.findById(cartAddBo.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Product product = productRepository.findById(cartAddBo.getProductId())
                .orElseThrow(() -> new BusinessException("商品不存在"));

        ProductSku resolvedSku = productSkuService.requireEnabledSku(
                product.getId(), cartAddBo.getProductSku());
        // 紧急兼容：无启用 SKU 的商品统一使用 null 作为购物车合并键，避免历史占位值 pro 造成重复购物车行。
        String skuKey = resolvedSku != null ? resolvedSku.getSkuCode() : null;

        Optional<Cart> existingCart = cartRepository.findByUserIdAndProductIdAndProductSku(
                cartAddBo.getUserId(), cartAddBo.getProductId(), skuKey);

        Cart cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
            int newQty = cart.getQuantity() + cartAddBo.getQuantity();
            productSkuService.validateStock(product.getId(), cart.getProductSku(), newQty);
            cart.setQuantity(newQty);
            log.info("更新购物车商品数量, cartId: {}, newQuantity: {}", cart.getId(), cart.getQuantity());
        } else {
            cart = new Cart();
            cart.setUser(user);
            cart.setProduct(product);
            cart.setQuantity(cartAddBo.getQuantity());
            cart.setSelected(cartAddBo.getSelected());
            applySkuToCartLine(cart, product, skuKey, cartAddBo.getQuantity());
            log.info("创建购物车记录，自动填充商品信息: name={}, price={}, sku={}",
                    cart.getProductName(), cart.getProductPrice(), cart.getProductSku());
        }

        Cart savedCart = cartRepository.save(cart);

        // 记录用户行为：添加到购物车
        try {
            UserBehaviorService userBehaviorService = ApplicationContextProvider.getBean(UserBehaviorService.class);
            userBehaviorService.recordBehavior(cartAddBo.getUserId(), cartAddBo.getProductId(), "cart", 0);
            log.info("记录用户添加购物车行为成功, userId: {}, productId: {}", cartAddBo.getUserId(), cartAddBo.getProductId());
        } catch (Exception e) {
            log.error("记录用户添加购物车行为失败", e);
        }

        return savedCart;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(List<Long> cartIds) {
        log.info("从购物车移除商品, cartIds: {}", cartIds);

        cartRepository.deleteByIdIn(cartIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long userId, List<Long> cartIds) {
        log.info("从购物车移除商品, userId: {}, cartIds: {}", userId, cartIds);

        // 先查询这些cartIds对应的购物车商品，确保只删除当前用户的商品
        List<Cart> carts = cartRepository.findByIdIn(cartIds);
        List<Long> userCartIds = carts.stream()
                .filter(cart -> cart.getUser().getId().equals(userId))
                .map(Cart::getId)
                .collect(Collectors.toList());

        if (!userCartIds.isEmpty()) {
            cartRepository.deleteByIdIn(userCartIds);
            log.info("成功删除用户{}的购物车商品，cartIds: {}", userId, userCartIds);
        } else {
            log.warn("未找到用户{}的购物车商品，cartIds: {}", userId, cartIds);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long userId, Long productId) {
        log.info("从购物车移除商品, userId: {}, productId: {}", userId, productId);

        cartRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRemoveFromCart(Long userId, List<Long> productIds) {
        log.info("批量移除购物车商品, userId: {}, productIds: {}", userId, productIds);

        cartRepository.deleteByUserIdAndProductIds(userId, productIds);
    }

    @Override
    public List<CartVo> getCartList(Long userId) {
        log.info("查询用户购物车列表, userId: {}", userId);

        List<Cart> cartList = cartRepository.findByUserIdOrderByCreateTimeDesc(userId);

        return cartList.stream().map(cart -> {
            CartVo cartVo = new CartVo();
            BeanUtils.copyProperties(cart, cartVo);
            cartVo.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
            cartVo.setProductId(cart.getProduct() != null ? cart.getProduct().getId() : null);

            // 查询商品信息
            Product product = cart.getProduct();
            if (product != null) {
                cartVo.setProductName(product.getName());
                cartVo.setProductImage(product.getMainImage());
                cartVo.setPrice(product.getPrice());
            }

            // 计算小计
            if (cartVo.getPrice() != null && cart.getQuantity() != null) {
                cartVo.setSubtotal(cartVo.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            }

            return cartVo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<CartVo> getSelectedCartItems(Long userId) {
        log.info("查询购物车已选商品, userId: {}", userId);

        List<Cart> cartList = cartRepository.findByUserIdAndSelectedOrderByCreateTimeDesc(userId, (byte) 1);

        return cartList.stream().map(cart -> {
            CartVo cartVo = new CartVo();
            BeanUtils.copyProperties(cart, cartVo);
            cartVo.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
            cartVo.setProductId(cart.getProduct() != null ? cart.getProduct().getId() : null);

            // 查询商品信息
            Product product = cart.getProduct();
            if (product != null) {
                cartVo.setProductName(product.getName());
                cartVo.setProductImage(product.getMainImage());
                cartVo.setPrice(product.getPrice());
            }

            // 计算小计
            if (cartVo.getPrice() != null && cart.getQuantity() != null) {
                cartVo.setSubtotal(cartVo.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            }

            return cartVo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(CartUpdateBo cartUpdateBo) {
        log.info("修改购物车商品数量, userId: {}, productId: {}, quantity: {}",
                cartUpdateBo.getUserId(), cartUpdateBo.getProductId(), cartUpdateBo.getQuantity());

        if (cartUpdateBo.getQuantity() == null) {
            throw new BusinessException("商品数量不能为空");
        }

        cartRepository.updateQuantity(
                cartUpdateBo.getUserId(),
                cartUpdateBo.getProductId(),
                cartUpdateBo.getQuantity()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSku(CartUpdateBo cartUpdateBo) {
        log.info("修改购物车商品SKU, userId: {}, productId: {}, productSku: {}",
                cartUpdateBo.getUserId(), cartUpdateBo.getProductId(), cartUpdateBo.getProductSku());

        if (cartUpdateBo.getProductSku() == null) {
            throw new BusinessException("SKU规格不能为空");
        }

        Cart cart = cartRepository.findByUserIdAndProductId(
                cartUpdateBo.getUserId(), cartUpdateBo.getProductId())
                .orElseThrow(() -> new BusinessException("购物车商品不存在"));

        Product product = cart.getProduct();
        applySkuToCartLine(cart, product, cartUpdateBo.getProductSku(), cart.getQuantity());
        cartRepository.save(cart);

        log.info("成功更新购物车商品SKU, cartId: {}, newProductSku: {}", cart.getId(), cartUpdateBo.getProductSku());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSku(Long userId, Long productId, String productSku) {
        log.info("修改购物车商品规格, userId: {}, productId: {}, productSku: {}", userId, productId, productSku);

        Cart cart = cartRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new BusinessException("购物车商品不存在"));

        applySkuToCartLine(cart, cart.getProduct(), productSku, cart.getQuantity());
        cartRepository.save(cart);

        log.info("成功更新购物车商品SKU, cartId: {}, newProductSku: {}", cart.getId(), productSku);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSelected(Long userId, Long productId, Byte selected) {
        log.info("修改购物车商品选中状态, userId: {}, productId: {}, selected: {}", userId, productId, selected);

        cartRepository.updateSelected(userId, productId, selected);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateSelected(Long userId, List<Long> productIds, Byte selected) {
        log.info("批量修改购物车商品选中状态, userId: {}, productIds: {}, selected: {}", userId, productIds, selected);

        cartRepository.updateSelectedBatch(userId, productIds, selected);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleSelected(Long cartId, Boolean selected) {
        log.info("切换购物车商品选中状态, cartId: {}, selected: {}", cartId, selected);

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new BusinessException("购物车商品不存在"));

        cart.setSelected(selected ? (byte) 1 : (byte) 0);
        cartRepository.save(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleAllSelected(Long userId, Boolean selected) {
        log.info("全选/取消全选购物车商品, userId: {}, selected: {}", userId, selected);

        cartRepository.updateSelectedAll(userId, selected ? (byte) 1 : (byte) 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void comprehensiveUpdate(CartUpdateBo cartUpdateBo) {
        log.info("综合更新购物车商品, userId: {}, cartId: {}, quantity: {}, productSku: {}, selected: {}",
                cartUpdateBo.getUserId(), cartUpdateBo.getCartId(), cartUpdateBo.getQuantity(),
                cartUpdateBo.getProductSku(), cartUpdateBo.getSelected());

        // 根据cartId查询购物车记录
        Cart cart = cartRepository.findById(cartUpdateBo.getCartId())
                .orElseThrow(() -> new BusinessException("购物车商品不存在"));

        // 检查是否只修改了SKU
        boolean onlySkuChanged = false;
        if (cartUpdateBo.getProductSku() != null && !cartUpdateBo.getProductSku().equals(cart.getProductSku())
                && cartUpdateBo.getQuantity() == null && cartUpdateBo.getSelected() == null) {
            onlySkuChanged = true;
        }

        if (onlySkuChanged) {
            // 为新SKU单独创建购物车记录
            String newSku = cartUpdateBo.getProductSku();
            // 检查新SKU是否已存在
            Optional<Cart> existingCart = cartRepository.findByUserIdAndProductIdAndProductSku(
                    cartUpdateBo.getUserId(), cart.getProduct().getId(), newSku);

            if (existingCart.isPresent()) {
                Cart existingCartItem = existingCart.get();
                int mergedQty = existingCartItem.getQuantity() + 1;
                productSkuService.validateStock(cart.getProduct().getId(), newSku, mergedQty);
                existingCartItem.setQuantity(mergedQty);
                cartRepository.save(existingCartItem);
            } else {
                Cart newCart = new Cart();
                BeanUtils.copyProperties(cart, newCart);
                newCart.setId(null);
                newCart.setQuantity(1);
                applySkuToCartLine(newCart, cart.getProduct(), newSku, 1);
                cartRepository.save(newCart);
            }

            // 更新原记录的商品数量（减少1）
            if (cart.getQuantity() > 1) {
                cart.setQuantity(cart.getQuantity() - 1);
                cartRepository.save(cart);
            } else {
                // 如果原数量为1，删除原记录
                cartRepository.delete(cart);
            }
        } else {
            // 不是只修改SKU，直接更新指定字段
            if (cartUpdateBo.getQuantity() != null) {
                cart.setQuantity(cartUpdateBo.getQuantity());
            }
            if (cartUpdateBo.getProductSku() != null) {
                applySkuToCartLine(cart, cart.getProduct(), cartUpdateBo.getProductSku(),
                        cartUpdateBo.getQuantity() != null ? cartUpdateBo.getQuantity() : cart.getQuantity());
            }
            if (cartUpdateBo.getSelected() != null) {
                cart.setSelected(cartUpdateBo.getSelected());
            }
            cartRepository.save(cart);
        }

        log.info("成功综合更新购物车商品, cartId: {}", cartUpdateBo.getCartId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        log.info("清空用户购物车, userId: {}", userId);
        cartRepository.deleteByUserId(userId);
        log.info("成功清空用户购物车, userId: {}", userId);
    }

    @Override
    public BigDecimal getCartTotalAmount(Long userId) {
        log.info("获取购物车总金额, userId: {}", userId);

        List<Cart> cartList = cartRepository.findByUserIdOrderByCreateTimeDesc(userId);
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Cart cart : cartList) {
            Product product = cart.getProduct();
            if (product != null && cart.getQuantity() != null) {
                BigDecimal price = product.getPrice();
                if (price != null) {
                    BigDecimal subtotal = price.multiply(new BigDecimal(cart.getQuantity()));
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }

        log.info("购物车总金额, userId: {}, totalAmount: {}", userId, totalAmount);
        return totalAmount;
    }

    @Override
    public BigDecimal getSelectedCartTotalAmount(Long userId) {
        log.info("获取购物车已选商品总金额, userId: {}", userId);

        List<Cart> cartList = cartRepository.findByUserIdAndSelectedOrderByCreateTimeDesc(userId, (byte) 1);
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Cart cart : cartList) {
            Product product = cart.getProduct();
            if (product != null && cart.getQuantity() != null) {
                BigDecimal price = product.getPrice();
                if (price != null) {
                    BigDecimal subtotal = price.multiply(new BigDecimal(cart.getQuantity()));
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }

        log.info("购物车已选商品总金额, userId: {}, totalAmount: {}", userId, totalAmount);
        return totalAmount;
    }

    @Override
    public List<Cart> getSelectedCartItemsEntity(Long userId) {
        log.info("获取用户购物车中已选中的商品, userId: {}", userId);

        return cartRepository.findByUserIdAndSelectedOrderByCreateTimeDesc(userId, (byte) 1);
    }

    @Override
    public List<CartVo> getCartItemsByIds(List<Long> cartIds) {
        log.info("根据购物车ID列表获取购物车商品, cartIds: {}", cartIds);

        List<Cart> cartList = cartRepository.findByIdIn(cartIds);

        return cartList.stream().map(cart -> {
            CartVo cartVo = new CartVo();
            BeanUtils.copyProperties(cart, cartVo);
            cartVo.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
            cartVo.setProductId(cart.getProduct() != null ? cart.getProduct().getId() : null);

            // 查询商品信息
            Product product = cart.getProduct();
            if (product != null) {
                cartVo.setProductName(product.getName());
                cartVo.setProductImage(product.getMainImage());
                cartVo.setPrice(product.getPrice());
            }

            // 计算小计
            if (cartVo.getPrice() != null && cart.getQuantity() != null) {
                cartVo.setSubtotal(cartVo.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            }

            return cartVo;
        }).collect(Collectors.toList());
    }

    @Override
    public void removeCartItems(List<Long> cartIds) {
        log.info("移除购物车商品, cartIds: {}", cartIds);

        cartRepository.deleteByIdIn(cartIds);
    }

    /** cart.product_sku 存 product_sku.sku_code；有 SKU 时用 SKU 价图并校验库存 */
    private void applySkuToCartLine(Cart cart, Product product, String skuCodeInput, int quantity) {
        ProductSku sku = productSkuService.requireEnabledSku(product.getId(), skuCodeInput);
        cart.setProductName(product.getName());
        if (sku != null) {
            cart.setProductSku(sku.getSkuCode());
            cart.setProductPrice(sku.getPrice());
            cart.setProductImage(sku.getImage() != null && !sku.getImage().isBlank()
                    ? sku.getImage() : product.getMainImage());
            productSkuService.validateStock(product.getId(), sku.getSkuCode(), quantity);
        } else {
            // 紧急兼容：无启用 SKU 的商品不再保存前端历史占位值（如 pro），避免后续结算按 SKU 表误校验。
            cart.setProductSku(null);
            cart.setProductPrice(product.getPrice());
            cart.setProductImage(product.getMainImage());
        }
    }
}