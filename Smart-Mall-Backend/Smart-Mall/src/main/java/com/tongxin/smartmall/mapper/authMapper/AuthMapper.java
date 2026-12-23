package com.tongxin.smartmall.mapper.authMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Title: AuthMapper
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.authMapper
 * @Date: 2026/2/3 13:53
 * @Description: 认证mapper（mybatis-plus）
 */
@Mapper
public interface AuthMapper extends BaseMapper<User> {

}
