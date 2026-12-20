package com.campus.runner.controller;

import com.campus.runner.common.Result;
import com.campus.runner.service.SliderCaptchaService;
import com.campus.runner.vo.SliderCaptchaVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公开的图像滑动验证码接口。
 */
@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
@Tag(name = "验证码", description = "注册与注销账户使用的图像滑动验证码")
public class CaptchaController {

    private final SliderCaptchaService sliderCaptchaService;

    /**
     * 获取一组新的背景图、拼图块和一次性验证码 ID。
     */
    @Operation(operationId = "getSliderCaptcha", summary = "获取图像滑动验证码",
            description = "公开接口。返回带缺口的背景图、可拖动的拼图块和 captchaId；"
                    + "将滑块拖动到缺口位置后，把 captchaId 与 captchaX（水平偏移像素）随注册或注销请求提交。"
                    + "目标位置只保存在服务端，验证码 120 秒内有效且每次验证都会消费。")
    @GetMapping("/slider")
    public Result<SliderCaptchaVO> slider() {
        return Result.ok(sliderCaptchaService.createChallenge());
    }
}
