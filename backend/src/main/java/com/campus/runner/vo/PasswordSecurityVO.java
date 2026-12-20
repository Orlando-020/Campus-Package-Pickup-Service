package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 密码安全性评估结果。
 *
 * <p>强密码标准：长度至少 8 位，同时包含大写字母、小写字母、数字和特殊字符。
 * 弱密码不会阻止注册或修改，但接口和前端会明确提示用户尽快修改密码。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "密码安全性评估：弱密码会提示尽快修改，建议使用大小写字母、数字和特殊字符组合")
public class PasswordSecurityVO {

    @Schema(description = "密码强度：STRONG 较高、WEAK 较低", allowableValues = {"STRONG", "WEAK"}, example = "WEAK")
    private String strength;

    @Schema(description = "是否为弱密码；true 时建议立即修改密码", example = "true")
    private boolean weak;

    @Schema(description = "安全性提示信息", example = "密码安全性过低，需更改密码；建议使用大小写字母、数字和特殊字符组合，长度至少 8 位。")
    private String message;

    @Schema(description = "尚未满足的安全建议；强密码时为空数组")
    private List<String> suggestions;

    public static PasswordSecurityVO evaluate(String password) {
        String value = password == null ? "" : password;
        List<String> suggestions = new ArrayList<>();
        if (value.length() < 8) {
            suggestions.add("长度至少 8 位");
        }
        if (value.chars().noneMatch(Character::isUpperCase)) {
            suggestions.add("包含大写字母");
        }
        if (value.chars().noneMatch(Character::isLowerCase)) {
            suggestions.add("包含小写字母");
        }
        if (value.chars().noneMatch(Character::isDigit)) {
            suggestions.add("包含数字");
        }
        if (value.chars().noneMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch))) {
            suggestions.add("包含特殊字符");
        }
        boolean weak = !suggestions.isEmpty();
        String strength = weak ? "WEAK" : "STRONG";
        String message = weak
                ? "密码安全性过低，需更改密码；建议使用大小写字母、数字和特殊字符组合，长度至少 8 位。"
                : "密码强度较高，符合安全建议。";
        return new PasswordSecurityVO(strength, weak, message, suggestions);
    }
}
