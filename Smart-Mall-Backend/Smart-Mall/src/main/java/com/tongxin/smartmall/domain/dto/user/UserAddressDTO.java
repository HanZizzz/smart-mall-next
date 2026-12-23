package com.tongxin.smartmall.domain.dto.user;

import com.tongxin.smartmall.common.constants.RegexConstants;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: UserAddressDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.user
 * @Date: 2026/3/7 14:43
 * @Description: 用户地址DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressDTO {

    /** 收件人姓名 */
    @NotBlank(message = ValidationMessages.RECIPIENT_IS_EMPTY)
    @Pattern(regexp = RegexConstants.RECIPIENT, message = ValidationMessages.RECIPIENT_INVALID)
    private String recipient;

    /** 联系电话 */
    @NotBlank(message = ValidationMessages.PHONE_IS_EMPTY)
    @Pattern(regexp = RegexConstants.PHONE, message = ValidationMessages.PHONE_INVALID)
    private String phone;

    /** 省份 */
    @NotBlank(message = ValidationMessages.PROVINCE_IS_EMPTY)
    private String province;

    /** 城市 */
    @NotBlank(message = ValidationMessages.CITY_IS_EMPTY)
    private String city;

    /** 区县 */
    @NotBlank(message = ValidationMessages.DISTRICT_IS_EMPTY)
    private String district;

    /** 详细地址 */
    @NotBlank(message = ValidationMessages.DETAIL_ADDRESS_IS_EMPTY)
    @Pattern(regexp = RegexConstants.DETAIL_ADDRESS, message = ValidationMessages.DETAIL_ADDRESS_INVALID)
    private String detailAddress;

    /** 是否默认地址（0:非默认 1:默认） */
    private Byte asDefault;
}
