package com.campus.runner.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 图像滑动验证码挑战。目标缺口横坐标只保存在服务端，不会返回给客户端。
 */
@Data
@Schema(description = "图像滑动验证码挑战：背景图与拼图块均为 PNG data URL，目标位置由服务端校验")
public class SliderCaptchaVO {

    @Schema(description = "验证码 ID；提交注册或注销时需要原样回传", example = "6f0c1e0e-8a7f-4a5e-9e8e-5f0f1e2d3c4b")
    private String captchaId;

    @Schema(description = "带缺口标记的背景图（PNG data URL，320×160）")
    private String backgroundImage;

    @Schema(description = "待拖动拼图块（PNG data URL，透明背景）")
    private String puzzleImage;

    @Schema(description = "背景图原始宽度（像素）", example = "320")
    private int canvasWidth;

    @Schema(description = "背景图原始高度（像素）", example = "160")
    private int canvasHeight;

    @Schema(description = "拼图块原始宽度（像素）", example = "52")
    private int puzzleWidth;

    @Schema(description = "拼图块原始高度（像素）", example = "52")
    private int puzzleHeight;

    @Schema(description = "拼图块所在的纵向位置（像素）", example = "48")
    private int puzzleY;

    @Schema(description = "滑块最大水平偏移量（像素）", example = "268")
    private int maxOffset;

    @Schema(description = "验证码有效期（秒）", example = "120")
    private int expiresInSeconds;
}
