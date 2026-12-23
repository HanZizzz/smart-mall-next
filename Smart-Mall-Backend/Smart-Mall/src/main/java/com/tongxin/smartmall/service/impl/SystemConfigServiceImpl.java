package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.entity.Dictionary;
import com.tongxin.smartmall.domain.vo.dictionary.DictUnAuthVo;
import com.tongxin.smartmall.mapper.dictionaryMapper.SysDictMapper;
import com.tongxin.smartmall.service.SystemConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Title: SystemConfigServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/7 13:58
 * @Description: 系统配置服务实现类
 */
@Service
public class SystemConfigServiceImpl implements SystemConfigService {

	@Autowired
	private SysDictMapper sysDictMapper;

	/**
	 * 获取字典配置（未认证）
	 * @return 配置list
	 */
	@Override
	public List<DictUnAuthVo> getUnauthorisedAccess() {

		List<Dictionary> list = sysDictMapper.selectList(
				new LambdaQueryWrapper<Dictionary>()
						.in(Dictionary::getDictType, BizConstant.Dictionary.UNAUTHORISED_ACCESS)
		);

		return list.stream().map(entity -> {
			DictUnAuthVo vo = new DictUnAuthVo();
			BeanUtils.copyProperties(entity, vo);
			return vo;
		}).toList();
	}
}
