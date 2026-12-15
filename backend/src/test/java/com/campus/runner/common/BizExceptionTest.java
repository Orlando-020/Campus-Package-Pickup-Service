package com.campus.runner.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BizExceptionTest {

    @Test
    void shouldKeepCustomCodeAndMessage() {
        BizException exception = new BizException(409, "订单已被其他同学接单");

        assertThat(exception).isInstanceOf(RuntimeException.class);
        assertThat(exception.getCode()).isEqualTo(409);
        assertThat(exception.getMessage()).isEqualTo("订单已被其他同学接单");
    }

    @Test
    void shouldUseDefaultOrResultCodeConstructors() {
        BizException defaultCode = new BizException("参数不合法");
        BizException notFound = new BizException(ResultCode.NOT_FOUND);

        assertThat(defaultCode.getCode()).isEqualTo(400);
        assertThat(defaultCode.getMessage()).isEqualTo("参数不合法");
        assertThat(notFound.getCode()).isEqualTo(404);
        assertThat(notFound.getMessage()).isEqualTo("资源不存在");
    }
}
