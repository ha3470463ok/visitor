package com.ruoyi.system.service.wechat;

import com.ruoyi.common.core.domain.model.WechatSend;

public interface IWechatService {

    /**
     * 公众号消息推送
     *
     * @param cmd
     * @return
     */
    Boolean sendMsg(WechatSend cmd);
}
