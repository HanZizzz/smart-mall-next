package com.tongxin.smartmall.controller.admin;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.apache.poi.ss.formula.functions.Trend;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tongxin.smartmall.domain.http.HttpResponseEntity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.validation.annotation.Validated;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.tongxin.smartmall.utils.IpUtil;
import io.swagger.v3.oas.annotations.Operation;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.dto.admin.AdminUserCreateDTO;
import com.tongxin.smartmall.domain.dto.admin.AdminUserDetailDTO;
import com.tongxin.smartmall.domain.dto.admin.AdminUserModifyDTO;
import com.tongxin.smartmall.domain.dto.admin.AdminUserPageDTO;
import com.tongxin.smartmall.domain.dto.admin.AdminUserRoleModifyDTO;
import com.tongxin.smartmall.domain.dto.admin.AdminUserStatusModifyDTO;
import com.tongxin.smartmall.domain.bo.admin.AdminUserCreateBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserDetailBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserPageBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserRoleModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserStatusModifyBo;
import com.tongxin.smartmall.domain.dto.admin.DashboardSummaryDTO;
import com.tongxin.smartmall.domain.bo.admin.DashboardSummaryBo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserDetailVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserPageVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserRoleVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardSummaryVo;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserCreateBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserDetailBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserModifyBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserPageBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserRoleModifyBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTOAdminUserStatusModifyBoConverter;
import com.tongxin.smartmall.domain.converter.admin.DTODashboardSummaryBoConverter;
import com.tongxin.smartmall.domain.dto.admin.DashboardTrendDTO;
import com.tongxin.smartmall.domain.bo.admin.DashboardTrendBo;
import com.tongxin.smartmall.domain.vo.admin.DashboardCategoryRatioVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardRevenueTrendVo;
import com.tongxin.smartmall.domain.vo.admin.DashboardTrendVo;
import com.tongxin.smartmall.domain.converter.admin.DTODashboardTrendBoConverter;
import com.tongxin.smartmall.service.AdminDashboardService;
import com.tongxin.smartmall.service.AdminUserService;

import java.util.List;

/**
 * @Title: AdminOperateController
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.controller
 * @Date: 2026/2/3 11:35
 * @Description: 管理员操作控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@Tag(name = "管理员操作控制器", description = "管理员信息修改，权限信息修改等")
public class AdminOperateController {

	@Autowired
	private AdminDashboardService adminDashboardService;

	@Autowired
	private AdminUserService adminUserService;

	/** 该控制器方法需要至少admin权限 */
	/** 角色与权限 */
	// 获取所有角色列表（超级管理员，平台管理员）
	// 查询指定角色信息（超级管理员，平台管理员）
	// 添加角色（超级管理员）
	// 修改指定角色信息（超级管理员）
	// 删除角色（超级管理员）
	// 获取所有权限列表（超级管理员，平台管理员）
	// 查询指定权限信息（超级管理员，平台管理员）
	// 添加权限（超级管理员）
	// 修改指定权限信息（超级管理员）
	// 删除权限（超级管理员）
	// 查询指定角色权限列表（超级管理员）
	// 修改指定角色权限（超级管理员）
	// 清空指定角色权限（超级管理员）

	/** 账号操作 */
	// 添加平台管理员账号（超级管理员）
	// 修改平台管理员账号（超级管理员）
	// 删除平台管理员账号（超级管理员）
	// 查询平台管理员账号列表（超级管理员，平台管理员）
	// 修改指定账号角色（超级管理员）
	// 修改指定账号权限（超级管理员）
	// 清空指定账号角色（超级管理员）
	// 强制指定用户下线（超级管理员，平台管理员）
	// 拉黑指定账号（超级管理员，平台管理员）
	// 添加平台客服账号（超级管理员，平台管理员）


	@Operation(summary = "顶部核心指标统计接口", description = "获取系统的核心统计汇总数据，包括总数和今日新增/变化数")
	@GetMapping("/dashboard/summary")
	public HttpResponseEntity<?> getDashboardSummary(HttpServletRequest request,
													 HttpServletResponse response,
													 @Validated @ModelAttribute DashboardSummaryDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			DashboardSummaryBo bo = DTODashboardSummaryBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			DashboardSummaryVo summaryVo = adminDashboardService.getDashboardSummary(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(summaryVo);
		} catch (Exception e) {
			log.error("获取统计汇总数据失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}


	// 数据可视化图表接口 (Trend Charts APIs)
	@Operation(summary = "订单趋势接口", description = "获取系统订单数量趋势图表")
	@GetMapping("/dashboard/trend/orders")
	public HttpResponseEntity<?> getOrderTrend(HttpServletRequest request,
											   HttpServletResponse response,
											   @Validated @ModelAttribute DashboardTrendDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			DashboardTrendBo bo = DTODashboardTrendBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			DashboardTrendVo vo = adminDashboardService.getOrderTrend(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取订单趋势数据失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}


	// 用户增长趋势接口：
	@Operation(summary = "用户增长趋势接口", description = "获取系统用户增长数量趋势图表")
	@GetMapping("/dashboard/trend/users")
	public HttpResponseEntity<?> getUserTrend(HttpServletRequest request,
											  HttpServletResponse response,
											  @Validated @ModelAttribute DashboardTrendDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			DashboardTrendBo bo = DTODashboardTrendBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			DashboardTrendVo vo = adminDashboardService.getUserTrend(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取用户增长趋势数据失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}


// 3. 顶部导航栏接口 (Header/Layout APIs)
// 用于渲染页面右上角的全局状态和用户信息。

// 3.1 当前登录用户信息接口：
// 功能描述：获取当前管理员的头像、昵称、角色等信息（渲染右上角“管理员”菜单）。
// 接口：GET /admin/user/profile 或 /auth/current

// 3.2 消息通知简报接口：
// 功能描述：获取右上角小铃铛的未读消息数量（图中的红点 3）以及最新的几条通知列表。
// 接口：GET /admin/notifications/unread


	@Operation(summary = "营收趋势接口", description = "获取系统营收金额趋势图表")
	@GetMapping("/dashboard/trend/revenue")
	public HttpResponseEntity<?> getRevenueTrend(HttpServletRequest request,
												 HttpServletResponse response,
												 @Validated @ModelAttribute DashboardTrendDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			DashboardTrendBo bo = DTODashboardTrendBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			DashboardRevenueTrendVo vo = adminDashboardService.getRevenueTrend(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取营收趋势数据失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	@Operation(summary = "商品销量占比接口", description = "获取商品分类销量占比图表")
	@GetMapping("/dashboard/sales/category-ratio")
	public HttpResponseEntity<?> getCategorySalesRatio(HttpServletRequest request,
										   HttpServletResponse response,
										   @Validated @ModelAttribute DashboardTrendDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			DashboardTrendBo bo = DTODashboardTrendBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			DashboardCategoryRatioVo vo = adminDashboardService.getCategorySalesRatio(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取商品销量占比数据失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

// 	用户列表分页接口
// GET /admin/users
// 用途：加载表格数据，支持分页、关键词搜索（用户名/邮箱/手机号）、状态筛选、角色筛选。
// 返回：每个用户必须包含 roles 列表（不是单个角色）。
	@Operation(summary = "用户列表分页接口", description = "加载用户管理表格数据，支持分页与筛选")
	@GetMapping("/users")
	public HttpResponseEntity<?> getUserPage(HttpServletRequest request,
									 HttpServletResponse response,
									 @Validated @ModelAttribute AdminUserPageDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserPageBo bo = DTOAdminUserPageBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			AdminUserPageVo vo = adminUserService.getUserPage(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取用户分页列表失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

// 用户详情接口
// GET /admin/users/{id}
// 用途：点击“查看/编辑”时获取单个用户完整信息。
// 返回：包含 roles 列表。
	@Operation(summary = "用户详情接口", description = "获取单个用户完整信息（包含角色列表）")
	@GetMapping("/users/{id}")
	public HttpResponseEntity<?> getUserDetail(HttpServletRequest request,
									   HttpServletResponse response,
									   @PathVariable("id") Long id) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserDetailDTO dto = new AdminUserDetailDTO();
			dto.setUserId(id);

			AdminUserDetailBo bo = DTOAdminUserDetailBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			AdminUserDetailVo vo = adminUserService.getUserDetail(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(vo);
		} catch (Exception e) {
			log.error("获取用户详情失败，请求ID：{}，IP：{}，错误信息：{}",
					id, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

// 新增用户接口
// POST /admin/users
// 用途：点击“添加用户”创建账号。
// 入参：基础信息 + roleIds（角色ID列表）。
	@Operation(summary = "新增用户接口", description = "管理员新增用户账号并绑定角色")
	@PostMapping("/users")
	public HttpResponseEntity<?> createUser(HttpServletRequest request,
									HttpServletResponse response,
									@Validated @RequestBody AdminUserCreateDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserCreateBo bo = DTOAdminUserCreateBoConverter.instance.dtoToBo(dto);
			bo.setIp(clientIp);
			bo.setRequest(request);

			adminUserService.createUser(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("用户创建成功");
		} catch (Exception e) {
			log.error("新增用户失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}


	@Operation(summary = "编辑用户基础信息接口", description = "修改用户名、邮箱、手机号、昵称、头像等基础信息")
	@PutMapping("/users/{id}")
	public HttpResponseEntity<?> modifyUserBaseInfo(HttpServletRequest request,
										HttpServletResponse response,
										@PathVariable("id") Long id,
										@Validated @ModelAttribute AdminUserModifyDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserModifyBo bo = DTOAdminUserModifyBoConverter.instance.dtoToBo(dto);
			bo.setUserId(id);
			bo.setIp(clientIp);
			bo.setRequest(request);
			bo.setAvatarFile(dto.getAvatar());

			adminUserService.modifyUserBaseInfo(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("用户基础信息修改成功");
		} catch (Exception e) {
			log.error("修改用户基础信息失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	// 获取角色列表接口
	// GET /admin/roles
	@Operation(summary = "获取角色列表接口", description = "获取角色列表数据")
	@GetMapping("/roles")
	public HttpResponseEntity<?> getRoleList(HttpServletRequest request,
									 HttpServletResponse response) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			List<AdminUserRoleVo> roleList = adminUserService.getRoleList();

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body(roleList);
		} catch (Exception e) {
			log.error("获取角色列表失败，IP：{}，错误信息：{}",
					clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}


	@Operation(summary = "修改用户角色接口", description = "保存用户角色多选结果")
	@PutMapping("/users/{id}/roles")
	public HttpResponseEntity<?> modifyUserRoles(HttpServletRequest request,
									HttpServletResponse response,
									@PathVariable("id") Long id,
									@Validated @RequestBody AdminUserRoleModifyDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserRoleModifyBo bo = DTOAdminUserRoleModifyBoConverter.instance.dtoToBo(dto);
			bo.setUserId(id);
			bo.setIp(clientIp);
			bo.setRequest(request);

			adminUserService.modifyUserRoles(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("用户角色修改成功");
		} catch (Exception e) {
			log.error("修改用户角色失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

	@Operation(summary = "启用/禁用用户接口", description = "根据状态值切换用户启用禁用状态")
	@PutMapping("/users/{id}/status")
	public HttpResponseEntity<?> modifyUserStatus(HttpServletRequest request,
									  HttpServletResponse response,
									  @PathVariable("id") Long id,
									  @Validated @RequestBody AdminUserStatusModifyDTO dto) {
		String clientIp = IpUtil.getRealIp(request);
		try {
			AdminUserStatusModifyBo bo = DTOAdminUserStatusModifyBoConverter.instance.dtoToBo(dto);
			bo.setUserId(id);
			bo.setIp(clientIp);
			bo.setRequest(request);

			adminUserService.modifyUserStatus(bo);

			response.setStatus(HttpResponseStatus.OK.value());
			return HttpResponseEntity.ok().body("用户状态修改成功");
		} catch (Exception e) {
			log.error("修改用户状态失败，请求：{}，IP：{}，错误信息：{}",
					dto, clientIp, e.getMessage(), e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().build();
		}
	}

// 角色下拉选项接口
// GET /admin/roles/options
// 用途：页面筛选“用户角色”下拉框、添加/编辑弹窗角色多选框的数据源。

// 重置密码接口（建议）
// POST /admin/users/{id}/reset-password
// 用途：管理员重置用户密码。


// 删除用户接口
// DELETE /admin/users/{id}
// 用途：删除账号（做软删除）。

// 批量状态更新接口
// POST /admin/users/batch/status
// 用途：批量启用/禁用。

// 用户统计接口
// GET /admin/users/statistics
// 用途：如果页面后续要显示用户总数、活跃数、禁用数等统计卡片。

}
