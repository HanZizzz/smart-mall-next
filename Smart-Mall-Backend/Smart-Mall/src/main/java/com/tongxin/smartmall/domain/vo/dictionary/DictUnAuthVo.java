package com.tongxin.smartmall.domain.vo.dictionary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: DictUnAuthVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo
 * @Date: 2026/2/7 14:58
 * @Description: 未认证获取字典配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictUnAuthVo {
	private String dictType;
	private String dictCode;
	private String dictName;
}
