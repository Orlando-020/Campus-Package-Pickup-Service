import request from '@/utils/request'

/**
 * 获取一组新的图像滑动验证码（公开接口）。
 */
export function getSliderCaptcha() {
  return request.get('/api/captcha/slider')
}
