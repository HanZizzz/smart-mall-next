package com.tongxin.smartmall.domain.bo.product;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * @Title: PdCategoryModifyBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/8 15:10
 * @Description: 商品分类修改业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryModifyBo {
	@NotNull(message = ValidationMessages.ID_REQUIRED)
	private Long id;
	private String name;

	@TableField(insertStrategy = FieldStrategy.ALWAYS)
	private Long parentId;

	private Byte level;
	private Integer sort;
	private MultipartFile iconFile;
	private Byte status;

	private LocalDateTime updateTime;
	private String ip;
}
