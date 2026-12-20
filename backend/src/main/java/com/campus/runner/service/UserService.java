package com.campus.runner.service;

import com.campus.runner.dto.LoginRequest;
import com.campus.runner.dto.ProfileUpdateRequest;
import com.campus.runner.dto.RegisterRequest;
import com.campus.runner.dto.RunnerApplyRequest;
import com.campus.runner.dto.AccountDeleteRequest;
import com.campus.runner.dto.ChangePasswordRequest;
import com.campus.runner.vo.LoginVO;
import com.campus.runner.vo.PasswordSecurityVO;
import com.campus.runner.vo.RegisterVO;
import com.campus.runner.vo.UserVO;

/**
 * 用户认证与资料管理业务接口。
 */
public interface UserService {

    /**
     * 注册用户：校验滑动验证码和用户名唯一、加密密码并保存，角色仅允许 USER 或 RUNNER；
     * 弱密码仍可注册，但返回密码安全性评估和警告提示。
     */
    RegisterVO register(RegisterRequest request);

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
     * 申请必须提供联系电话：可使用资料中已有电话，或在请求中补充新电话。
     */
    UserVO applyRunner(Long userId, RunnerApplyRequest request);

    /**
     * 修改当前用户的昵称、手机号、头像，只更新非空字段。
     */
    UserVO updateProfile(Long userId, ProfileUpdateRequest request);

    /**
     * 修改当前用户登录密码：先校验原密码；弱新密码会返回安全性评估和警告，但不阻止修改。
     */
    PasswordSecurityVO changePassword(Long userId, ChangePasswordRequest request);

    /**
     * 注销当前账户：校验登录密码、滑动验证码和进行中订单；注销后匿名化资料并使旧 token 失效。
     */
    void deleteAccount(Long userId, AccountDeleteRequest request);
}
