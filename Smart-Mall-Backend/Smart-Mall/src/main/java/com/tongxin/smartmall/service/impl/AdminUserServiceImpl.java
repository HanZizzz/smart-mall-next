package com.tongxin.smartmall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.bo.admin.AdminUserCreateBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserDetailBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserPageBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserRoleModifyBo;
import com.tongxin.smartmall.domain.bo.admin.AdminUserStatusModifyBo;
import com.tongxin.smartmall.domain.entity.Role;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.entity.UserRole;
import com.tongxin.smartmall.domain.vo.admin.AdminUserDetailVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserItemVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserPageVo;
import com.tongxin.smartmall.domain.vo.admin.AdminUserRoleVo;
import com.tongxin.smartmall.mapper.authMapper.AuthMapper;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.mapper.authMapper.RoleRepository;
import com.tongxin.smartmall.mapper.authMapper.UserRoleRepository;
import com.tongxin.smartmall.service.AdminUserService;
import com.tongxin.smartmall.utils.FileUploadUtil;
import com.tongxin.smartmall.utils.PasswordEncoderUtil;
import com.tongxin.smartmall.utils.config.FileUploadConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

/**
 * @Description: 管理端用户服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    private final AuthMapper authMapper;
    private final AuthRepository authRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public AdminUserPageVo getUserPage(AdminUserPageBo bo) {
        int page = (bo.getPage() == null || bo.getPage() < 1) ? 1 : bo.getPage();
        int size = (bo.getSize() == null || bo.getSize() < 1) ? 10 : bo.getSize();
        if (size > 100) {
            size = 100;
        }

        String keyword = StringUtils.hasText(bo.getKeyword()) ? bo.getKeyword().trim() : null;
        String roleCode = StringUtils.hasText(bo.getRoleCode()) ? bo.getRoleCode().trim() : null;
        Byte status = bo.getStatus();

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreateTime);

        if (status != null) {
            queryWrapper.eq(User::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getEmail, keyword)
                    .or()
                    .like(User::getPhone, keyword));
        }

        if (StringUtils.hasText(roleCode)) {
            Optional<Role> roleOptional = roleRepository.findByRoleCode(roleCode);
            if (roleOptional.isEmpty()) {
                AdminUserPageVo emptyPageVo = new AdminUserPageVo();
                emptyPageVo.setPage(page);
                emptyPageVo.setSize(size);
                emptyPageVo.setTotal(0L);
                emptyPageVo.setTotalPages(0);
                emptyPageVo.setRecords(new ArrayList<>());
                return emptyPageVo;
            }

            Long roleId = roleOptional.get().getId();
            queryWrapper.inSql(User::getId, "SELECT ur.user_id FROM user_role ur WHERE ur.role_id = " + roleId);
        }

        Page<User> mpPage = new Page<>(page, size);
        IPage<User> userPage = authMapper.selectPage(mpPage, queryWrapper);

        List<AdminUserItemVo> records = new ArrayList<>();
        for (User user : userPage.getRecords()) {
            AdminUserItemVo itemVo = new AdminUserItemVo();
            itemVo.setId(user.getId());
            itemVo.setAvatar(user.getAvatar());
            itemVo.setUsername(user.getUsername());
            itemVo.setEmail(user.getEmail());
            itemVo.setPhone(user.getPhone());
            itemVo.setStatus(user.getStatus());
            itemVo.setCreateTime(user.getCreateTime());
            itemVo.setLastLoginTime(user.getLastLoginTime());

            List<Role> roles = roleRepository.findRolesByUserId(user.getId());
            List<AdminUserRoleVo> roleVos = new ArrayList<>();
            for (Role role : roles) {
                AdminUserRoleVo roleVo = new AdminUserRoleVo();
                roleVo.setRoleId(role.getId());
                roleVo.setRoleCode(role.getRoleCode());
                roleVo.setRoleName(role.getRoleName());
                roleVos.add(roleVo);
            }
            itemVo.setRoles(roleVos);
            records.add(itemVo);
        }

        AdminUserPageVo pageVo = new AdminUserPageVo();
        pageVo.setPage(page);
        pageVo.setSize(size);
        pageVo.setTotal(userPage.getTotal());
        pageVo.setTotalPages((int) userPage.getPages());
        pageVo.setRecords(records);
        return pageVo;
    }

    @Override
    public AdminUserDetailVo getUserDetail(AdminUserDetailBo bo) {
        if (bo.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        User user = authMapper.selectById(bo.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        AdminUserDetailVo detailVo = new AdminUserDetailVo();
        detailVo.setId(user.getId());
        detailVo.setUsername(user.getUsername());
        detailVo.setNickname(user.getNickname());
        detailVo.setEmail(user.getEmail());
        detailVo.setPhone(user.getPhone());
        detailVo.setAvatar(user.getAvatar());
        detailVo.setGender(user.getGender());
        detailVo.setBirthday(user.getBirthday());
        detailVo.setStatus(user.getStatus());
        detailVo.setCreateTime(user.getCreateTime());
        detailVo.setLastLoginTime(user.getLastLoginTime());

        List<Role> roles = roleRepository.findRolesByUserId(user.getId());
        List<AdminUserRoleVo> roleVos = new ArrayList<>();
        for (Role role : roles) {
            AdminUserRoleVo roleVo = new AdminUserRoleVo();
            roleVo.setRoleId(role.getId());
            roleVo.setRoleCode(role.getRoleCode());
            roleVo.setRoleName(role.getRoleName());
            roleVos.add(roleVo);
        }
        detailVo.setRoles(roleVos);

        return detailVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modifyUserBaseInfo(AdminUserModifyBo bo) {
        if (bo.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        User user = authMapper.selectById(bo.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        if (StringUtils.hasText(bo.getUsername()) && !bo.getUsername().equals(user.getUsername())) {
            Long usernameCount = authMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, bo.getUsername())
                    .ne(User::getId, bo.getUserId()));
            if (usernameCount != null && usernameCount > 0) {
                throw new IllegalArgumentException("该用户名已被其他用户使用");
            }
            user.setUsername(bo.getUsername());
        }

        if (StringUtils.hasText(bo.getEmail()) && !bo.getEmail().equals(user.getEmail())) {
            Long emailCount = authMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, bo.getEmail())
                    .ne(User::getId, bo.getUserId()));
            if (emailCount != null && emailCount > 0) {
                throw new IllegalArgumentException("该邮箱已被其他用户使用");
            }
            user.setEmail(bo.getEmail());
        }

        if (StringUtils.hasText(bo.getPhone()) && !bo.getPhone().equals(user.getPhone())) {
            Long phoneCount = authMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, bo.getPhone())
                    .ne(User::getId, bo.getUserId()));
            if (phoneCount != null && phoneCount > 0) {
                throw new IllegalArgumentException("该手机号已被其他用户使用");
            }
            user.setPhone(bo.getPhone());
        }

        if (StringUtils.hasText(bo.getNickname())) {
            user.setNickname(bo.getNickname());
        }

        if (bo.getAvatarFile() != null && !bo.getAvatarFile().isEmpty()) {
            try {
                String avatarPath = FileUploadUtil.uploadFileReturnWebPath(
                        bo.getAvatarFile(),
                        BizConstant.PathParam.AVATAR_COMPLETE_PATH,
                        FileUploadConfig.DEFAULT_ALLOWED_IMAGE_TYPES,
                        FileUploadUtil.TIMESTAMP_NAME_GENERATOR
                );
                user.setAvatar(avatarPath);
            } catch (IOException e) {
                log.error("管理员修改用户头像失败，userId：{}，错误：{}", bo.getUserId(), e.getMessage());
                throw new IllegalArgumentException("头像上传失败：" + e.getMessage());
            }
        }

        user.setUpdateTime(LocalDateTime.now());
        authMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(AdminUserCreateBo bo) {
        if (bo.getRoleIds() == null || bo.getRoleIds().isEmpty()) {
            throw new IllegalArgumentException("角色ID列表不能为空");
        }

        String username = StringUtils.hasText(bo.getUsername()) ? bo.getUsername().trim() : null;
        String email = StringUtils.hasText(bo.getEmail()) ? bo.getEmail().trim() : null;
        String phone = StringUtils.hasText(bo.getPhone()) ? bo.getPhone().trim() : null;

        if (authRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("该用户名已存在");
        }
        if (authRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("该邮箱已被注册");
        }
        if (authRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("该手机号已被注册");
        }

        List<Long> distinctRoleIds = new ArrayList<>(new LinkedHashSet<>(bo.getRoleIds()));
        List<Role> roles = roleRepository.findAllById(distinctRoleIds);
        if (roles.size() != distinctRoleIds.size()) {
            throw new IllegalArgumentException("存在无效的角色ID");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordEncoderUtil.encode(bo.getPassword()));
        user.setNickname(bo.getNickname());
        user.setEmail(email);
        user.setPhone(phone);
        user.setGender(bo.getGender() == null ? 0 : bo.getGender());
        user.setBirthday(bo.getBirthday());
        user.setStatus(bo.getStatus() == null ? BizConstant.accStatus.ENABLE : bo.getStatus());
        user.setCreateTime(now);
        user.setUpdateTime(now);

        User savedUser = authRepository.save(user);

        List<UserRole> userRoles = new ArrayList<>();
        for (Role role : roles) {
            userRoles.add(new UserRole(null, savedUser, role));
        }
        userRoleRepository.saveAll(userRoles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modifyUserRoles(AdminUserRoleModifyBo bo) {
        if (bo.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (bo.getRoleIds() == null) {
            throw new IllegalArgumentException("角色ID列表不能为空");
        }

        User user = authMapper.selectById(bo.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        List<Long> distinctRoleIds = new ArrayList<>(new LinkedHashSet<>(bo.getRoleIds()));
        List<Role> roles = roleRepository.findAllById(distinctRoleIds);
        if (roles.size() != distinctRoleIds.size()) {
            throw new IllegalArgumentException("存在无效的角色ID");
        }

        userRoleRepository.deleteByUserId(bo.getUserId());

        List<UserRole> userRoles = new ArrayList<>();
        for (Role role : roles) {
            userRoles.add(new UserRole(null, user, role));
        }
        if (!userRoles.isEmpty()) {
            userRoleRepository.saveAll(userRoles);
        }
    }

    @Override
    public List<AdminUserRoleVo> getRoleList() {
        List<Role> roles = roleRepository.findAll();
        List<AdminUserRoleVo> roleVos = new ArrayList<>();
        for (Role role : roles) {
            AdminUserRoleVo roleVo = new AdminUserRoleVo();
            roleVo.setRoleId(role.getId());
            roleVo.setRoleCode(role.getRoleCode());
            roleVo.setRoleName(role.getRoleName());
            roleVos.add(roleVo);
        }
        return roleVos;
    }

    @Override
    public void modifyUserStatus(AdminUserStatusModifyBo bo) {
        if (bo.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (bo.getStatus() == null || (bo.getStatus() != 0 && bo.getStatus() != 1)) {
            throw new IllegalArgumentException("status只能是0或1");
        }

        User user = authMapper.selectById(bo.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        user.setStatus(bo.getStatus());
        user.setUpdateTime(LocalDateTime.now());
        authMapper.updateById(user);
    }
}
