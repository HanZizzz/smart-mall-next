package com.tongxin.smartmall.mapper.productMapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.domain.bo.product.PdViewAdminBo;
import com.tongxin.smartmall.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * @Title: ProductAdminMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.productMapper
 * @Date: 2026/2/11 17:10
 * @Description: 管理员商品mapper
 */
@Mapper
public interface ProductAdminMapper {

	/**
	 * 管理员多条件分页查询商品
	 * @param page 分页对象
	 * @param bo 筛选条件BO
	 * @return 分页结果（Map集合，key为字段名，value为值）
	 */
	IPage<Map<String, Object>> selectProductAdminPage(Page<Map<String, Object>> page, @Param("bo") PdViewAdminBo bo);
}
