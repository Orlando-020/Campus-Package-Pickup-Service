package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.entity.SysUser;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.RunnerAuditService;
import com.campus.runner.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 管理员跑腿员认证审核业务实现。
 */
@Service
@RequiredArgsConstructor
public class RunnerAuditServiceImpl implements RunnerAuditService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RUNNER = "RUNNER";
    private static final int CERT_PENDING = 1;
    private static final int CERT_APPROVED = 2;
    private static final int CERT_REJECTED = 3;

    private final SysUserMapper sysUserMapper;

    @Override
    public List<UserVO> listPending() {
        return sysUserMapper.selectPendingRunners().stream().map(UserVO::from).toList();
    }

    @Override
    @Transactional
    public UserVO audit(Long userId, Boolean pass) {
        if (userId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "用户 ID 不能为空");
        }
        if (pass == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "pass 不能为空");
        }
        SysUser target = sysUserMapper.selectByIdForUpdate(userId);
        if (target == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (!Integer.valueOf(CERT_PENDING).equals(target.getCertStatus())) {
            throw new BizException(ResultCode.CONFLICT, "该用户不在待审核状态");
        }

        if (Boolean.TRUE.equals(pass) && !StringUtils.hasText(target.getPhone())) {
            throw new BizException(ResultCode.BAD_REQUEST, "申请人未提供电话，无法通过认证");
        }

        SysUser patch = new SysUser();
        patch.setId(userId);
        if (Boolean.TRUE.equals(pass)) {
            patch.setRole(ROLE_RUNNER);
            patch.setCertStatus(CERT_APPROVED);
        } else {
            patch.setRole(ROLE_USER);
            patch.setCertStatus(CERT_REJECTED);
        }
        sysUserMapper.updateById(patch);
        return UserVO.from(sysUserMapper.selectById(userId));
    }
}
