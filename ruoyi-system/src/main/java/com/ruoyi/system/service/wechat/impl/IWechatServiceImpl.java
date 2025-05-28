package com.ruoyi.system.service.wechat.impl;

import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.client.OfficialAccountsClient;
import com.ruoyi.common.config.AppletProperties;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.RedisKey;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.WeChatTemplateMsg;
import com.ruoyi.common.core.domain.model.WechatSend;
import com.ruoyi.common.utils.http.HttpClientUtils;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.wechat.IWechatService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class IWechatServiceImpl implements IWechatService {

    private static final String REQUEST_URL = "https://api.weixin.qq.com/sns/oauth2/access_token";

    private static final String GRANT_TYPE = "authorization_code";

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private AppletProperties appletProperties;

    @Autowired
    private OfficialAccountsClient officialAccountsClient;

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public Boolean sendMsg(WechatSend cmd,String templateId) {
        // 模板参数
        // openId代表一个唯一微信用户，即微信消息的接收人
        String openId = cmd.getOpenId();
        String accessToken = getAccessToken();
        // 公众号的模板id(也有相应的接口可以查询到)
        //String templateId = appletProperties.getTemplateId();
        String message = cmd.getMessage();
        if (StringUtils.isBlank(message)) {
            log.error("公众号消息体为空");
            return false;
        }
        Map<String, WeChatTemplateMsg> sendMsg = com.alibaba.fastjson.JSON.parseObject(message, new TypeReference<Map<String, WeChatTemplateMsg>>() {
        });
        Map<String, Object> sendBody = new HashMap<>();
        sendBody.put("touser", openId);               // openId
        sendBody.put("url", cmd.getUrl());         // 点击模板信息跳转地址
        sendBody.put("topcolor", "#FF0000");          // 顶色
        sendBody.put("data", sendMsg);                // 模板参数
        sendBody.put("template_id", templateId);      // 模板Id
        log.info("推送模板消息主体为：{}", JSONObject.toJSONString(sendBody));
        String resultString = officialAccountsClient.sendMessage(accessToken, sendBody);
        Map<String, Object> tokenMap = com.alibaba.fastjson.JSON.parseObject(resultString, new TypeReference<Map<String, Object>>() {
        });
        log.info("结果是: {}", JSON.toJSONString(tokenMap));
        String messageCode = String.valueOf(tokenMap.get("errcode"));
        String msgId = String.valueOf(tokenMap.get("msgid"));
        log.info("返回代码为：{}", msgId);
        return messageCode.equals("0") ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public JSONObject getSessionKeyOrOpenId(String code) throws IOException {
        Map<String, String> requestUrlParam = new HashMap<>();
        // 小程序appId，自己补充
        requestUrlParam.put("appid", appletProperties.getAppid());
        // 小程序secret，自己补充
        requestUrlParam.put("secret", appletProperties.getSecret());
        // 小程序端返回的code
        requestUrlParam.put("code", code);
        // 默认参数
        requestUrlParam.put("grant_type", GRANT_TYPE);

        // 发送post请求读取调用微信接口获取openid用户唯一标识
        String result = HttpClientUtils.doPost(REQUEST_URL, requestUrlParam);
        return JSON.parseObject(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindOpenId(String openId, String content) {
        // 校验手机号
        String phoneNumber = content.substring(6);
        if(phoneNumber.length() != 11){
            throw new RuntimeException("手机长度不符合要求");
        }
        SysUser sysUser = new SysUser();
        sysUser.setPhonenumber(phoneNumber);
        List<SysUser> sysUserList = sysUserMapper.selectUserList(sysUser);
        if(CollectionUtils.isEmpty(sysUserList)){
            throw new RuntimeException("根据手机号码查询不到用户信息，请联系管理员");
        }
        for(SysUser obj:sysUserList){
            obj.setOpenId(openId);
            sysUserMapper.updateUser(obj);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSysUserByOpenId(String openId) {
        SysUser sysUser = new SysUser();
        sysUser.setOpenId(openId);
        List<SysUser> sysUserList = sysUserMapper.selectUserList(sysUser);
        if(CollectionUtils.isEmpty(sysUserList)){
            return;
        }
        for(SysUser obj:sysUserList){
            sysUserMapper.resetUserOpenId(obj.getUserId());
        }
    }

    private String getAccessToken() {
        /** 先从缓存中取openid，缓存中取不到 说明已经过期，则重新申请*/
        String accessToken = Strings.EMPTY;
        Object expires = redisTemplate.opsForValue().get(RedisKey.APPLET_TOKEN.format(appletProperties.getAppid()));
        if (expires != null) {
            return String.valueOf(expires);
        }
        String tokenString = officialAccountsClient.cgiBinToken(appletProperties.getAppid(), appletProperties.getSecret(), "client_credential");
        Map<String, Object> tokenMap = com.alibaba.fastjson.JSON.parseObject(tokenString, new TypeReference<Map<String, Object>>() {
        });
        if (tokenMap.containsKey(Constants.APPLET_ACCESS_TOKEN)) {
            Integer expiresIn = Convert.toInt(tokenMap.get(Constants.APPLET_EXPIRES_IN));
            accessToken = Convert.toStr(tokenMap.get(Constants.APPLET_ACCESS_TOKEN));
            redisTemplate.opsForValue().set(RedisKey.APPLET_TOKEN.format(appletProperties.getAppid()), accessToken, expiresIn - 1, TimeUnit.SECONDS);
        }
        /** access_token有效时长*/
        /** 过期时间减去10毫秒：10毫秒是网络连接的程序运行所占用的时间*/
        return accessToken;
    }
}
