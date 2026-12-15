package com.campus.runner.service;

import com.campus.runner.common.PageResult;
import com.campus.runner.vo.UserVO;

/**
 * 管理员用户管理业务接口。
 */
public interface AdminUserService {

    /**
     * 用户分页列表：支持按角色精确筛选、按用户名关键字模糊筛选。
     */
    PageResult<UserVO> listUsers(String role, String username, int pageNum, int pageSize);

    /**
     * 启用或禁用用户，不能禁用当前登录管理员自己。
     */
    UserVO updateStatus(Long adminId, Long userId, Integer status);

    /**
     * 调整用户角色，并同步维护跑腿员认证状态。
     */
    UserVO updateRole(Long adminId, Long userId, String role);
}
