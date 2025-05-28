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
    Boolean sendMsg(WechatSend cmd,String templateId);

    /**
     * 通过code获取公众号openId
     */
    JSONObject getSessionKeyOrOpenId(String code) throws IOException;

    /**
     * 通过手机号绑定
     * @param openId
     * @param content
     */
    void bindOpenId(String openId, String content);

    /**
     * 取消关注
     * @param openId
     */
    void deleteSysUserByOpenId(String openId);
}
