package com.campus.runner.vo;

import com.campus.runner.entity.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

/**
 * 注册成功返回：沿用用户信息字段，并附带密码安全性评估。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "注册成功返回：用户信息及密码安全性评估")
public class RegisterVO extends UserVO {

    @Schema(description = "密码安全性评估；weak=true 表示密码较弱，建议登录后在“我的”中修改密码")
    private PasswordSecurityVO passwordSecurity;

    public static RegisterVO from(SysUser user, PasswordSecurityVO passwordSecurity) {
        RegisterVO vo = new RegisterVO();
        BeanUtils.copyProperties(UserVO.from(user), vo);
        vo.setPasswordSecurity(passwordSecurity);
        return vo;
    }
}
