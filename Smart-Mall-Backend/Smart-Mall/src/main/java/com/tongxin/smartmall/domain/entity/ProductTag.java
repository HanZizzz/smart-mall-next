package com.tongxin.smartmall.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: ProductTag
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/3/6 8:11
 * @Description: 商品标签实体类
 */
@Data
@Entity
@TableName("product_tag")
@NoArgsConstructor
@AllArgsConstructor
public class ProductTag {
	@Id
	@TableId(type = IdType.AUTO)
	private Long id;                 // 关联记录ID
	private Long productId;          // 商品ID
	private Long tagId;              // 标签字典ID
	private LocalDateTime createTime;// 创建时间
	private LocalDateTime updateTime;// 更新时间
}
