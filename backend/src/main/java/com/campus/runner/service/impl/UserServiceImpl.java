package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.dto.LoginRequest;
import com.campus.runner.dto.ProfileUpdateRequest;
import com.campus.runner.dto.RegisterRequest;
import com.campus.runner.dto.RunnerApplyRequest;
import com.campus.runner.dto.AccountDeleteRequest;
import com.campus.runner.dto.ChangePasswordRequest;
import com.campus.runner.entity.SysUser;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.mapper.ContactMessageMapper;
import com.campus.runner.mapper.ReviewMapper;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.SliderCaptchaService;
import com.campus.runner.service.UserService;
import com.campus.runner.util.JwtUtil;
import com.campus.runner.vo.LoginVO;
import com.campus.runner.vo.PasswordSecurityVO;
import com.campus.runner.vo.RegisterVO;
import com.campus.runner.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Set;

/**
 * 用户认证与资料管理业务实现。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RUNNER = "RUNNER";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final Set<String> REGISTERABLE_ROLES = Set.of(ROLE_USER, ROLE_RUNNER);

    private static final int CERT_STATUS_NONE = 0;
    private static final int CERT_STATUS_PENDING = 1;
    private static final int CERT_STATUS_APPROVED = 2;
    private static final int STATUS_NORMAL = 1;
    private static final int DEFAULT_CREDIT_SCORE = 100;

    private static final int USERNAME_MAX_LENGTH = 50;
    private static final int NICKNAME_MAX_LENGTH = 50;
    private static final int PHONE_MAX_LENGTH = 20;
    private static final int AVATAR_MAX_LENGTH = 255;

    private static final String TOKEN_TYPE = "Bearer";

    private final SysUserMapper sysUserMapper;
    private final OrderTaskMapper orderTaskMapper;
    private final ReviewMapper reviewMapper;
    private final ContactMessageMapper contactMessageMapper;
    private final SliderCaptchaService sliderCaptchaService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public RegisterVO register(RegisterRequest request) {
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        String username = requireText(request.getUsername(), "用户名不能为空");
        validateLength(username, USERNAME_MAX_LENGTH, "用户名");
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "密码不能为空");
        }
        String role = normalizeRegisterRole(request.getRole());
        String nickname = StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : username;
        validateLength(nickname, NICKNAME_MAX_LENGTH, "昵称");
        String phone = trimToNull(request.getPhone());
        validateLength(phone, PHONE_MAX_LENGTH, "手机号");
        if (ROLE_RUNNER.equals(role) && phone == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "注册跑腿员必须提供电话");
        }

        // 先校验滑动验证码：失败时验证码已消费；用户名唯一性检查放在验证码之后，避免绕过验证枚举账号。
        sliderCaptchaService.verifyAndConsume(request.getCaptchaId(), request.getCaptchaX());

        if (sysUserMapper.selectByUsername(username) != null) {
            throw new BizException(ResultCode.CONFLICT, "用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setRole(role);
        // 需求允许注册时直接选择 RUNNER，这里将其视为已通过认证，保证“跑腿员均为已认证状态”；
        // 以 USER 注册的账号 cert_status=0，后续可通过 /api/user/runner/apply 进入待审核流程。
        user.setCertStatus(ROLE_RUNNER.equals(role) ? CERT_STATUS_APPROVED : CERT_STATUS_NONE);
        user.setCreditScore(DEFAULT_CREDIT_SCORE);
        user.setStatus(STATUS_NORMAL);
        try {
            sysUserMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            // 数据库唯一索引兜底，处理并发注册同一用户名的场景
            throw new BizException(ResultCode.CONFLICT, "用户名已存在");
        }
        return RegisterVO.from(getRequiredUser(user.getId()), PasswordSecurityVO.evaluate(request.getPassword()));
    }

    @Override
    public LoginVO login(LoginRequest request) {
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        String username = requireText(request.getUsername(), "用户名不能为空");
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "密码不能为空");
        }

        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        return new LoginVO(token, TOKEN_TYPE, UserVO.from(user));
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        return UserVO.from(getActiveUser(userId));
    }

    @Override
    @Transactional
    public UserVO applyRunner(Long userId, RunnerApplyRequest request) {
        SysUser user = getActiveUser(userId);
        if (!ROLE_USER.equals(user.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅普通用户可以申请跑腿员认证");
        }
        Integer certStatus = user.getCertStatus();
        if (Integer.valueOf(CERT_STATUS_PENDING).equals(certStatus)) {
            throw new BizException(ResultCode.CONFLICT, "跑腿员认证审核中，请勿重复提交");
        }
        if (Integer.valueOf(CERT_STATUS_APPROVED).equals(certStatus)) {
            throw new BizException(ResultCode.CONFLICT, "已通过跑腿员认证");
        }

        String requestedPhone = request == null ? null : trimToNull(request.getPhone());
        String phone = requestedPhone != null ? requestedPhone : trimToNull(user.getPhone());
        if (phone == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "申请成为跑腿员必须提供电话");
        }
        validateLength(phone, PHONE_MAX_LENGTH, "手机号");

        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setPhone(phone);
        patch.setCertStatus(CERT_STATUS_PENDING);
        sysUserMapper.updateById(patch);
        return UserVO.from(getRequiredUser(userId));
    }

    @Override
    @Transactional
    public UserVO updateProfile(Long userId, ProfileUpdateRequest request) {
        getActiveUser(userId);
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        boolean hasNickname = request.getNickname() != null;
        boolean hasPhone = request.getPhone() != null;
        boolean hasAvatar = request.getAvatar() != null;
        if (!hasNickname && !hasPhone && !hasAvatar) {
            throw new BizException(ResultCode.BAD_REQUEST, "至少需要修改昵称、手机号或头像中的一项");
        }

        SysUser patch = new SysUser();
        patch.setId(userId);
        if (hasNickname) {
            String nickname = requireText(request.getNickname(), "昵称不能为空");
            validateLength(nickname, NICKNAME_MAX_LENGTH, "昵称");
            patch.setNickname(nickname);
        }
        if (hasPhone) {
            String phone = request.getPhone().trim();
            validateLength(phone, PHONE_MAX_LENGTH, "手机号");
            patch.setPhone(phone);
        }
        if (hasAvatar) {
            String avatar = request.getAvatar().trim();
            validateLength(avatar, AVATAR_MAX_LENGTH, "头像地址");
            patch.setAvatar(avatar);
        }
        sysUserMapper.updateById(patch);
        return UserVO.from(getRequiredUser(userId));
    }

    @Override
    @Transactional
    public PasswordSecurityVO changePassword(Long userId, ChangePasswordRequest request) {
        SysUser user = getActiveUser(userId);
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        if (!StringUtils.hasText(request.getOldPassword()) || !StringUtils.hasText(request.getNewPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "原密码和新密码不能为空");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "原密码不正确");
        }
        PasswordSecurityVO security = PasswordSecurityVO.evaluate(request.getNewPassword());
        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserMapper.updateById(patch);
        return security;
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId, AccountDeleteRequest request) {
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        // 先消费验证码；验证码校验先于密码校验，避免同一验证码可被用来反复尝试密码。
        sliderCaptchaService.verifyAndConsume(request.getCaptchaId(), request.getCaptchaX());
        SysUser user = sysUserMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED, "账号已注销，请重新登录");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        if (ROLE_ADMIN.equals(user.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN, "管理员账号不支持自助注销");
        }
        if (!StringUtils.hasText(request.getPassword())
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.BAD_REQUEST, "密码错误，无法注销账户");
        }
        if (orderTaskMapper.countActiveOrdersByUser(userId) > 0) {
            throw new BizException(ResultCode.CONFLICT, "存在进行中的订单，请先处理完毕后再注销账户");
        }

        // 物理注销：先清除该用户相关的联系消息、订单（轨迹/评价级联删除）和评价，最后删除用户行；
        // 这样数据库中不再保留该账号的任何业务数据，用户名和电话可重新使用。
        contactMessageMapper.deleteByUser(userId);
        orderTaskMapper.deleteByParticipant(userId);
        reviewMapper.deleteByUser(userId);
        if (sysUserMapper.deleteById(userId) == 0) {
            throw new BizException(ResultCode.UNAUTHORIZED, "账号已注销，请重新登录");
        }
    }

    /**
     * 规范化注册角色：缺省为 USER；仅允许 USER / RUNNER；ADMIN 或其他值一律拒绝。
     */
    private String normalizeRegisterRole(String requestedRole) {
        if (!StringUtils.hasText(requestedRole)) {
            return ROLE_USER;
        }
        String role = requestedRole.trim().toUpperCase(Locale.ROOT);
        if (!REGISTERABLE_ROLES.contains(role)) {
            throw new BizException(ResultCode.BAD_REQUEST, "role 仅允许 USER 或 RUNNER，禁止注册 ADMIN");
        }
        return role;
    }

    private SysUser getRequiredUser(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    /**
     * 获取状态正常的用户；被禁用的账号即使持有旧令牌也不能继续执行业务操作。
     */
    private SysUser getActiveUser(Long userId) {
        SysUser user = getRequiredUser(userId);
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        return user;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BizException(ResultCode.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private void validateLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new BizException(ResultCode.BAD_REQUEST, fieldName + "长度不能超过 " + maxLength + " 个字符");
        }
    }
}
