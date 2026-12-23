package com.tongxin.smartmall.domain.converter.activity;

import com.tongxin.smartmall.domain.bo.activity.ActivityCreateBo;
import com.tongxin.smartmall.domain.dto.activity.ActivityCreateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DTOActivityCreateBoConverter {
	DTOActivityCreateBoConverter instance = Mappers.getMapper(DTOActivityCreateBoConverter.class);
	ActivityCreateBo dtoToBo(ActivityCreateDTO dto);
}
