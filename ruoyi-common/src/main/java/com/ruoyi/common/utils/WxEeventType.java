package com.ruoyi.common.utils;

import lombok.Getter;

/**
 * description
 * company
 *
 * @author
 * @date
 */
@Getter
public enum WxEeventType {
    /**
     * 关注公众号
     */
    SUBSCRIBE("subscribe"),
    /**
     * 取消关注公众号
     */
    UNSUBSCRIBE("unsubscribe");

    private String code;

    WxEeventType(String code) {
        this.code = code;
    }
}
