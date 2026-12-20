package com.campus.runner.vo;

import com.campus.runner.entity.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息视图对象，不包含密码等敏感字段。
 */
@Data
@Schema(description = "用户信息视图对象，不包含密码等敏感字段")
public class UserVO {

    @Schema(description = "用户 ID", example = "2")
    private Long id;

    @Schema(description = "登录账号", example = "student")
    private String username;

    @Schema(description = "昵称", example = "测试-student")
    private String nickname;

    @Schema(description = "手机号", example = "13800000000")
    private String phone;

    @Schema(description = "头像图片 URL", example = "/uploads/avatar.png")
    private String avatar;

    @Schema(description = "角色：USER、RUNNER、ADMIN", example = "USER")
    private String role;

    @Schema(description = "跑腿员认证状态：0 未认证、1 待审核、2 已通过、3 已驳回", example = "0")
    private Integer certStatus;

    @Schema(description = "信誉分，默认 100，最高 100，最低 0；跑腿员低于 60 分暂停接单", example = "100")
    private Integer creditScore;

    @Schema(description = "账号状态：1 启用、0 禁用", example = "1")
    private Integer status;

    @Schema(description = "注册时间", example = "2026-12-15 18:00:00")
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
