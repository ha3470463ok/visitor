package com.ruoyi.common.core.domain.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 启动类
 *
 * @author shenhj
 * @date 2022/11/24 16:33
 */
@Data
public class WechatSend {

    @NotNull(message = "openId不得为null！")
    @NotBlank(message = "openId不得为空！")
    //@Schema(description = "openId",example = "oE-Fg535v1ON6gSu_WPdhwZ2WlSE")
    private String openId;

    private String url;

    @NotNull(message = "推送内容格式不得为null！")
    @NotBlank(message = "推送内容格式不得为空！")
    //@Schema(description = "推送内容格式",example = "{\"keyword1\":{\"value\":\"helloWord\"}}")
    private String message;


}
