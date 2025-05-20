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

    private String ToUserName;

    private String FromUserName;

    private Long CreateTime;

    private String MsgType;

    private Integer FuncFlag;

    /**
     * 回复的消息内容
     */
    private String Content;

}

