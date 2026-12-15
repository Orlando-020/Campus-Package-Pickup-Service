package com.campus.runner.service;

import com.campus.runner.vo.UserVO;

import java.util.List;

/**
 * 管理员跑腿员认证审核业务接口。
 */
public interface RunnerAuditService {

    /**
     * 查询待审核的跑腿员（cert_status=1），按更新时间升序。
     */
    List<UserVO> listPending();

    /**
     * 审核跑腿员认证：pass=true 通过（role=RUNNER、cert_status=2）；
     * pass=false 驳回（role=USER、cert_status=3）。
     */
    UserVO audit(Long userId, Boolean pass);
}
