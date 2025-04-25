package com.ruoyi.system.service.wechat;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.model.WechatSend;

import java.io.IOException;

public interface IWechatService {

    /**
     * 公众号消息推送
     *
     * @param cmd
     * @return
     */
    Boolean sendMsg(WechatSend cmd);

    /**
     * 通过code获取公众号openId
     */
    JSONObject getSessionKeyOrOpenId(String code) throws IOException;


}
