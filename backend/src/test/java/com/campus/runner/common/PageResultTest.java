package com.campus.runner.common;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResultTest {

    @Test
    void shouldHoldTotalListPageNumAndPageSize() {
        List<String> rows = List.of("a", "b");

        PageResult<String> page = new PageResult<>(25L, rows, 2, 10);

        assertThat(page.getTotal()).isEqualTo(25L);
        assertThat(page.getList()).containsExactly("a", "b");
        assertThat(page.getPageNum()).isEqualTo(2);
        assertThat(page.getPageSize()).isEqualTo(10);
    }
}
