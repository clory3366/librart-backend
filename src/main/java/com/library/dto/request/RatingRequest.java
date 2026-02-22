package com.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 评分请求DTO
 */
@Data
public class RatingRequest {

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    private Integer score;

    @Size(max = 500, message = "评论最多500字")
    private String comment;
}
