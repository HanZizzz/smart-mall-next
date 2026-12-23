package com.tongxin.smartmall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tongxin.smartmall.domain.bo.product.*;
import com.tongxin.smartmall.domain.converter.product.*;
import com.tongxin.smartmall.domain.dto.product.*;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.vo.product.PdCategoryListAdminVo;
import com.tongxin.smartmall.domain.vo.product.PdHotCategoryVo;
import com.tongxin.smartmall.domain.vo.product.PdCategoryTreeAdminVo;
import com.tongxin.smartmall.domain.vo.product.ProductAdminVo;
import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.ProductService;
import com.tongxin.smartmall.service.ProductUserService;
import com.tongxin.smartmall.utils.IpUtil;

import ch.qos.logback.core.subst.Token;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title: ProductOperateController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/2/5 19:03
 * @Description: 商品操作控制器
 */
@Slf4j
@RestController
@RequestMapping("/product")
@Tag(name = "商品操作控制器", description = "添加商品，上架商品等操作")
public class ProductOperateController {

	@Autowired
	private ProductService productService;

	@Autowired
	private ProductUserService productUserService;


	// 获取所有商品分类（支持分页查询）
//	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	@GetMapping("/category")
	public HttpResponseEntity<?> productCategoryList(HttpServletRequest request,
												 HttpServletResponse response,
													 @Validated PdCategoryListDTO dto
												 ){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			PdCategoryListBo bo = DTOPdCategoryListBoConverter.instance.dtoToBo(dto, clientIp);
			IPage<PdCategoryListAdminVo> pdCategoryAdminVo = productService.getProductCategoryList(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(pdCategoryAdminVo);
		} catch (BusinessException e) {
			log.warn("业务异常：{}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("查询失败，查询信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 获取所有商品分类（支持分页查询）
//	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	@GetMapping("/tree-category")
	public HttpResponseEntity<?> productCategoryTreeList(HttpServletRequest request,
													 HttpServletResponse response,
													 @Validated PdCategoryListDTO dto
	){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);


		try {
			PdCategoryListBo bo = DTOPdCategoryListBoConverter.instance.dtoToBo(dto, clientIp);
			bo.setRequest(request);
			IPage<PdCategoryTreeAdminVo> treePage = productService.getProductCategoryTree(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(treePage);
		} catch (BusinessException e) {
			log.warn("业务异常：{}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("查询失败，查询信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 获取热门商品分类，按销量或访问量排序，支持分页查询
	// 返回分类列表
	// 每个分类包含当前分类的信息，还包含当前分类所含的商品数量，还包含当前分类最热门的几个商品（默认1个）
	// 商品信息包含id、名称、图片URL、价格等基本信息
	@GetMapping("/hot-category")
	public HttpResponseEntity<?> productHotCategoryList(HttpServletRequest request,
											 HttpServletResponse response,
											 @Validated PdHotCategoryDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			PdHotCategoryBo bo = DTOPdHotCategoryBoConverter.instance.dtoToBo(dto, clientIp);
			IPage<PdHotCategoryVo> hotCategoryPage = productService.getHotProductCategory(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(hotCategoryPage);
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("查询热门商品分类失败，查询信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 添加商品类别（需管理员或超级管理员角色或相关权限）
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	@PostMapping(value = "/category", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public HttpResponseEntity<?> productCategoryAdd(HttpServletRequest request,
													HttpServletResponse response,
													@Validated @ModelAttribute PdCategoryDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			PdCategoryBo bo = DTOPdCategoryBoConverter.instance.dtoToBo(dto, clientIp);
			productService.addProductCategory(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("添加分类成功！");
		} catch (BusinessException e) {
//			log.warn("");
			throw e;
		} catch (Exception e){
			log.error("添加失败，添加信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	// 修改商品类别（需管理员或超级管理员角色或相关权限）
	@PutMapping("/category")
	public HttpResponseEntity<?> modifyProductCategory(HttpServletRequest request,
													   HttpServletResponse response,
													   @Validated @ModelAttribute PdCategoryModifyDTO dto){
		log.info("请求：");
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			PdCategoryModifyBo bo = DTOPdCategoryModifyBoConverter.instance.dtoToBo(dto);
			log.info("bo:{}", bo);
			bo.setIp(clientIp);
			productService.modifyProductCategory(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("修改分类成功！");
		} catch (BusinessException e) {
			log.warn("error：{}", e);
			throw e;
		} catch (Exception e){
			log.error("修改失败，修改信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 删除商品分类（暂不实现）

	// 创建商品（需商家角色或管理员角色，会获得当前商品权限）
	@PreAuthorize("@securityExpressionUtil.isProductOperable()")
	@PostMapping("/create")
	public HttpResponseEntity<?> productCreate(HttpServletRequest request,
											   HttpServletResponse response,
											   @Validated @ModelAttribute ProductCreateDTO dto){
//		log.info("请求：");
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			ProductCreateBo bo = DTOProductCreateBoConverter.instance.dtoToBo(dto);
			log.info("bo:{}", bo);
			bo.setIp(clientIp);
			bo.setRequest(request);

			productService.createProduct(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("添加商品成功！");
		} catch (BusinessException e) {
			log.warn("error：{}", e.getMessage());
			throw e;
		} catch (Exception e){
			log.error("添加商品失败，信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 修改商品信息（需该商品权限）
	@PreAuthorize("@securityExpressionUtil.isProductOperable()")
	@PutMapping("/modify")
	public HttpResponseEntity<?> productModify(HttpServletRequest request,
											   HttpServletResponse response,
											   @Validated @ModelAttribute ProductModifyDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			ProductModifyBo bo = DTOProductModifyBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			// 修正Bug：把DTO中接收到的图片对象放进 request 的 Attribute 中，供后续Service层提取
			request.setAttribute(com.tongxin.smartmall.common.constants.Field.Product.MAIN_IMAGE, dto.getMainImage());
			request.setAttribute(com.tongxin.smartmall.common.constants.Field.Product.IMAGES, dto.getImages());
			
			bo.setRequest(request);
			productService.modifyProduct(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("商品修改成功！");
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
//			throw new RuntimeException(e);
			log.error("修改商品失败，信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 上架下架商品（需该商品权限）（修改已包含）
	// 修改商品库存（需该商品权限）（修改已包含）

	// 查询商品（多条件分页）（普通用户）
	@GetMapping("/conditions")
	public HttpResponseEntity<?> selectProductList(HttpServletRequest request,
												   HttpServletResponse response,
												   @Validated PdViewUserDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {
			productUserService.validatePageParam(dto);
			ProductViewUserBo bo = BoProductConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			IPage<ProductUserVo> productUserVOIPage = productUserService.pageProductList(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(productUserVOIPage);
		} catch (BusinessException e) {
//			log.warn(e.getMessage());
			throw e;
		} catch (Exception e) {
//			throw new RuntimeException(e);
			log.error("查询商品失败，信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e// 打印日志帧，避免报错信息被隐藏
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 查询商品（多条件分页）（管理员用户）
	@PreAuthorize("@securityExpressionUtil.isProductOperable()")
	@GetMapping("/conditions-a")
	public HttpResponseEntity<?> selectProductListAdmin(HttpServletRequest request,
														HttpServletResponse response,
														@Validated PdViewAdminDTO dto){
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);

		try {

			PdViewAdminBo bo = DTOPdAdminProductBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			IPage<ProductAdminVo> pageProductAdminList = productUserService.pageProductAdminList(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(pageProductAdminList);
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("查询商品失败，信息：{}，IP：{}，错误信息：{}",
					dto,
					clientIp,
					e.getMessage(),
					e// 打印日志帧，避免报错信息被隐藏
			);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 给指定商品添加标签

	// 修改指定商品的标签

}
