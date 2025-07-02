package com.ruoyi.common.core.domain.entity;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class WeChatEmail {

    @NotNull(message = "用户id不能为null")
    private List<Long> userIdList;

    @NotNull(message = "消息体不能为null")
    @NotBlank(message = "消息体不能为空")
    private String content;

}
