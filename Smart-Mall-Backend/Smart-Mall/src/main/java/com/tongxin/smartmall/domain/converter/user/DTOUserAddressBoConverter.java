package com.tongxin.smartmall.domain.converter.user;

import com.tongxin.smartmall.domain.bo.user.UserAddressBo;
import com.tongxin.smartmall.domain.dto.user.UserAddressDTO;
import com.tongxin.smartmall.domain.vo.user.UserAddressVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @Title: DTOUserAddressBoConverter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.converter.user
 * @Date: 2026/3/7 14:50
 * @Description: 用户地址DTO与BO转换器
 */
@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DTOUserAddressBoConverter {

    DTOUserAddressBoConverter instance = Mappers.getMapper(DTOUserAddressBoConverter.class);

    /**
     * DTO转BO
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "request", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    UserAddressBo dtoToBo(UserAddressDTO dto);

    /**
     * BO转VO
     */
    UserAddressVo boToVo(UserAddressBo bo);
}
