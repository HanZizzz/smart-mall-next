package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.admin.AdminUserCreateBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserPageBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserDetailBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserRoleModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserStatusModifyBo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserDetailVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserPageVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserRoleVo;

import java.util.List;

/**
 * @Description: 管理端用户服务接口
 */
public interface AdminUserService {

    /**
     * 用户列表分页查询
     */
    AdminUserPageVo getUserPage(AdminUserPageBo bo);

    /**
     * 用户详情查询
     */
    AdminUserDetailVo getUserDetail(AdminUserDetailBo bo);

    /**
     * 编辑用户基础信息
     */
    void modifyUserBaseInfo(AdminUserModifyBo bo);

    /**
     * 新增用户
     */
    void createUser(AdminUserCreateBo bo);

    /**
     * 修改用户角色
     */
    void modifyUserRoles(AdminUserRoleModifyBo bo);

    /**
     * 获取角色列表
     */
    List<AdminUserRoleVo> getRoleList();

    /**
     * 修改用户启用/禁用状态
     */
    void modifyUserStatus(AdminUserStatusModifyBo bo);
}
