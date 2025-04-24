package com.ruoyi.common.utils;

import lombok.Data;

/**
 * description
 * company
 *
 * @author
 * @date 2022/12/8 13:45
 */

@Data
public class TextMessage {

    private String toUserName;

    private String fromUserName;

    private Long createTime;

    private String msgType;

    private Integer funcFlag;

    /**
     * 回复的消息内容
     */
    private String Content;

}

