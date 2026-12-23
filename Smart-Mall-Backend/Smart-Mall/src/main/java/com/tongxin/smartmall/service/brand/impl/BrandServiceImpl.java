package com.tongxin.smartmall.service.brand.impl;

import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.BrandConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.brand.BrandCreateBo;
import com.tongxin.smartmall.domain.entity.Brand;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.brand.BrandVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.brandMapper.BrandRepository;
import com.tongxin.smartmall.service.brand.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

	private final BrandRepository brandRepository;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BrandVo create(BrandCreateBo bo) {
		String code = bo.getBrandCode().trim().toUpperCase(Locale.ROOT);
		if (brandRepository.findByBrandCode(code).isPresent()) {
			throw new BusinessException(BizErrorCodes.BRAND_CODE_EXISTS, ServiceExMessages.BRAND_CODE_EXISTS);
		}
		String name = bo.getName().trim();
		if (brandRepository.findByName(name).isPresent()) {
			throw new BusinessException(BizErrorCodes.BRAND_NAME_EXISTS, ServiceExMessages.BRAND_NAME_EXISTS);
		}
		Brand brand = new Brand();
		brand.setBrandCode(code);
		brand.setName(name);
		brand.setLogo(bo.getLogo());
		brand.setDescription(bo.getDescription());
		brand.setSort(bo.getSort() != null ? bo.getSort() : 0);
		brand.setStatus(BrandConstant.ENABLED);
		return toVo(brandRepository.save(brand));
	}

	@Override
	@Transactional(readOnly = true)
	public List<BrandVo> listEnabled() {
		return brandRepository.findByStatusOrderBySortAscIdAsc(BrandConstant.ENABLED)
				.stream().map(this::toVo).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<BrandVo> listForAdmin() {
		return brandRepository.findAll().stream().map(this::toVo).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Brand requireEnabled(Long brandId) {
		Brand brand = brandRepository.findById(brandId)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.BRAND_NOT_FOUND, ServiceExMessages.BRAND_NOT_FOUND));
		if (!Objects.equals(BrandConstant.ENABLED, brand.getStatus())) {
			throw new BusinessException(BizErrorCodes.BRAND_NOT_FOUND, ServiceExMessages.BRAND_NOT_FOUND);
		}
		return brand;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void bindProductBrand(Product product, Long brandId, String brandName) {
		if (brandId != null) {
			Brand brand = requireEnabled(brandId);
			product.setBrandId(brand.getId());
			product.setBrand(brand.getName());
			return;
		}
		if (brandName == null || brandName.isBlank()) {
			product.setBrandId(null);
			product.setBrand(null);
			return;
		}
		String name = brandName.trim();
		Brand brand = brandRepository.findByName(name).orElseGet(() -> {
			Brand created = new Brand();
			created.setBrandCode(generateAutoCode(name));
			created.setName(name);
			created.setStatus(BrandConstant.ENABLED);
			created.setSort(0);
			return brandRepository.save(created);
		});
		product.setBrandId(brand.getId());
		product.setBrand(brand.getName());
	}

	private String generateAutoCode(String name) {
		String base = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
		if (base.isEmpty()) {
			base = "BRAND";
		}
		if (base.length() > 20) {
			base = base.substring(0, 20);
		}
		String code = base;
		int i = 1;
		while (brandRepository.findByBrandCode(code).isPresent()) {
			code = base + i++;
		}
		return code;
	}

	private BrandVo toVo(Brand brand) {
		BrandVo vo = new BrandVo();
		vo.setId(brand.getId());
		vo.setBrandCode(brand.getBrandCode());
		vo.setName(brand.getName());
		vo.setLogo(brand.getLogo());
		vo.setDescription(brand.getDescription());
		vo.setSort(brand.getSort());
		vo.setStatus(brand.getStatus());
		return vo;
	}
}
