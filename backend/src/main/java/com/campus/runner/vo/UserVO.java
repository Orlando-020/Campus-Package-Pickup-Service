package com.campus.runner.vo;

import com.campus.runner.entity.SysUser;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息视图对象，不包含密码等敏感字段。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private String phone;

    private String avatar;

    private String role;

    private Integer certStatus;

    private Integer creditScore;

    private Integer status;

    private LocalDateTime createTime;

    /**
     * 将用户实体转换为视图对象，过滤密码与更新时间。
     */
    public static UserVO from(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setCertStatus(user.getCertStatus());
        vo.setCreditScore(user.getCreditScore());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
