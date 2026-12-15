package com.campus.runner.service;

import com.campus.runner.dto.LoginRequest;
import com.campus.runner.dto.ProfileUpdateRequest;
import com.campus.runner.dto.RegisterRequest;
import com.campus.runner.vo.LoginVO;
import com.campus.runner.vo.UserVO;

/**
 * 用户认证与资料管理业务接口。
 */
public interface UserService {

    /**
     * 注册用户：校验用户名唯一、加密密码并保存，角色仅允许 USER 或 RUNNER。
     */
    UserVO register(RegisterRequest request);

    /**
     * 登录：校验用户名、密码与账号状态，成功后签发 JWT。
     */
    LoginVO login(LoginRequest request);

    /**
     * 查询当前登录用户信息。
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 普通用户提交跑腿员认证申请，把 cert_status 置为 1（待审核）。
     */
    UserVO applyRunner(Long userId);

    /**
     * 修改当前用户的昵称、手机号、头像，只更新非空字段。
     */
    UserVO updateProfile(Long userId, ProfileUpdateRequest request);
}
