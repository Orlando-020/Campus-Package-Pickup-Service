package com.campus.runner.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果。
 *
 * @param <T> 列表元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页查询结果")
public class PageResult<T> {

    /**
     * 总记录数。
     */
    @Schema(description = "总记录数", example = "42")
    private long total;

    /**
     * 当前页数据。
     */
    @Schema(description = "当前页数据")
    private List<T> list;

    /**
     * 当前页码，从 1 开始。
     */
    @Schema(description = "当前页码，从 1 开始", example = "1")
    private int pageNum;

    /**
     * 每页条数。
     */
    @Schema(description = "每页条数", example = "10")
    private int pageSize;
}
