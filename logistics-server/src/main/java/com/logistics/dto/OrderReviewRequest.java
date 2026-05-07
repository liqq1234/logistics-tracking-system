package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 物流评价请求 DTO
 */
@Data
public class OrderReviewRequest {

    @NotBlank(message = "运单号不能为空")
    private String orderNo;

    /**
     * 配送速度评分 1-5
     */
    @NotNull(message = "速度评分不能为空")
    @Min(value = 1, message = "评分最低为 1 分")
    @Max(value = 5, message = "评分最高为 5 分")
    private Integer speedScore;

    /**
     * 服务质量评分 1-5
     */
    @NotNull(message = "服务评分不能为空")
    @Min(value = 1, message = "评分最低为 1 分")
    @Max(value = 5, message = "评分最高为 5 分")
    private Integer serviceScore;

    /**
     * 评价内容
     */
    private String reviewContent;
}
