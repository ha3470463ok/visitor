package com.ruoyi.web.controller.wechat;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.model.WxServiceMsgDto;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.*;
import com.ruoyi.system.service.wechat.IWechatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 微信公众号获取openId回调
 *
 * @author shenhj
 * @date 2022/11/22 8:58
 */
@Slf4j
@RestController
@RequestMapping("/wechat/user")
@Tag(name = "微信小程序服务", description = "微信小程序服务")
public class WechatController extends BaseController {

    @Resource
    private IWechatService iWechatService;

    @Resource
    private RedisCache redisCache;

    @Anonymous
    @RequestMapping(value = "/subscribe/callBack")
    @Operation(summary = "微信公众号关注", description = "微信公众号关注", tags = {"微信小程序服务"})
    public String wechatSubscribeCallBack(@RequestParam(value = "signature", required = false) String signature,
                                          @RequestParam(value = "timestamp", required = false) String timestamp,
                                          @RequestParam(value = "echostr", required = false) String echostr,
                                          @RequestBody(required = false) WxServiceMsgDto wxServiceMsgDto) {
        log.info("signature信息：{}", signature);
        log.info("echostr信息：{}", echostr);
        log.info("wxServiceMsgDto信息：{}", JSON.toJSONString(wxServiceMsgDto));
        if (StringUtils.isNotEmpty(echostr)) {
            // 用于微信校验接口存在性，必须返回echostr
            return echostr;
        }


        //消息处理
        if (ObjectUtil.isNotEmpty(wxServiceMsgDto) && StringUtils.isNotEmpty(wxServiceMsgDto.getMsgType())) {
            String msgType = wxServiceMsgDto.getMsgType();
            // 只处理订阅与取消订阅消息
            if (StringUtils.isNotEmpty(wxServiceMsgDto.getEvent())) {
                String event = wxServiceMsgDto.getEvent();
                //取消订阅
                boolean unSubscribe = WxMessageType.EVENT.getCode().equals(msgType) &&
                        (WxEeventType.UNSUBSCRIBE.getCode().equals(event));
                if (unSubscribe) {
                    //TODO  删除对应的openId
                    String openId = wxServiceMsgDto.getFromUserName();
                    if (!StringUtils.isEmpty(openId)) {
                        iWechatService.deleteSysUserByOpenId(openId);
                    }
                }

                boolean subscribe = WxMessageType.EVENT.getCode().equals(msgType) &&
                        (WxEeventType.SUBSCRIBE.getCode().equals(event));
                if (subscribe) {
                    return "success";
                }
            }

            TextMessage msgDto = WechatMessageUtils.getDefaultTextMessage(wxServiceMsgDto.getFromUserName(), wxServiceMsgDto.getToUserName());
            if (msgType.equals(WxMessageType.TEXT.getCode())) {

                String openId = wxServiceMsgDto.getFromUserName();
                String content = wxServiceMsgDto.getContent();
                log.info("绑定openId{}{}", openId, content);
                if (content.startsWith("phone#")) {
                    try {
                        iWechatService.bindOpenId(openId, content);
                        msgDto.setContent(Constants.WECHAT_BIND_SUCCESS_MSG);
                    } catch (Exception e) {
                        log.error("绑定异常！" + e.getMessage());
                        msgDto.setContent(String.format(Constants.WECHAT_BIND_FAIL_MSG, "绑定失败，" + e.getMessage()));
                    }
                }else {
                    //msgDto.setContent(redisCache.getCacheObject(CacheConstants.SYS_CONFIG_KEY + "wechat.bind.reply"));
                    return "success";
                }


                log.info("发送消息内容：{}", JSON.toJSONString(msgDto));
                String messageToXml = WechatMessageUtils.textMessageToXml(msgDto);
                log.info("xml消息:{}", messageToXml);

                return messageToXml;

            } else {
                msgDto.setContent(String.format(Constants.WECHAT_BIND_FAIL_MSG, "绑定失败，请注意消息格式"));

                log.info("发送消息内容：{}", JSON.toJSONString(msgDto));
                String messageToXml = WechatMessageUtils.textMessageToXml(msgDto);
                log.info("xml消息:{}", messageToXml);

                return messageToXml;
            }
        }
        return "success";
    }


}
