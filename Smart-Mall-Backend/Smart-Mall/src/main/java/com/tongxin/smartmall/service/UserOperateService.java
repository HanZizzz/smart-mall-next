package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.user.UserAddressBo;
import com.tongxin.smartmall.domain.bo.user.UserCommentBO;
import com.tongxin.smartmall.domain.bo.user.UserModifyBo;
import com.tongxin.smartmall.domain.vo.user.UserInfoVo;

import java.util.List;

/**
 * @Title: UserOperateService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/3/7 9:03
 * @Description: 用户操作服务接口
 */
public interface UserOperateService {

	/**
	 * 获取当前用户信息
	 * @param userId 用户ID
	 * @return 用户信息Vo
	 */
	UserInfoVo getCurrUserInfo(Long userId);

	/**
	 * 用户修改个人信息
	 * @param bo 用户修改信息业务对象
	 */
	void modifyUserInfo(UserModifyBo bo);

	/**
	 * 用户添加地址
	 * @param bo 用户地址业务对象
	 */
	void addAddress(UserAddressBo bo);

	/**
	 * 用户修改地址
	 * @param bo 用户地址业务对象
	 */
	void updateAddress(UserAddressBo bo);

	/**
	 * 用户删除地址
	 * @param addressId 地址ID
	 * @param userId 用户ID
	 */
	void deleteAddress(Long addressId, Long userId);

	/**
	 * 获取用户地址列表
	 * @param userId 用户ID
	 * @return 地址列表
	 */
	List<UserAddressBo> getAddressList(Long userId);

	/**
	 * 用户评论
	 * @param bo 用户评论业务对象
	 */
	void comment(UserCommentBO bo);

	/**
	 * 获取商品评论列表
	 * @param productId 商品ID
	 * @param currentPage 当前页
	 * @param pageSize 每页显示数量
	 * @return 评论列表
	 */
	List<UserCommentBO> getProductCommentList(Long productId, Integer currentPage, Integer pageSize);
}
