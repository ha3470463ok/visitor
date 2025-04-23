package com.ruoyi.common.core.domain.model;

import lombok.Data;
import lombok.ToString;

/**
 * 启动类
 *
 * @author shenhj
 * @date 2022/11/29 18:34
 */
@Data
@ToString
public class WeChatTemplateMsg {

    /**
     * 消息
     */
    private String value;
    /**
     * 消息颜色
     */
    private String color;

    public WeChatTemplateMsg(String value) {
        this.value = value;
        this.color = "#173177";
    }

    public WeChatTemplateMsg(String value, String color) {
        this.value = value;
        this.color = color;
    }


}
