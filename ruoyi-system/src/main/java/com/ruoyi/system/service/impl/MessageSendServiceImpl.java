package com.ruoyi.system.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.entity.WeChatEmail;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.MessageSendService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MessageSendServiceImpl implements MessageSendService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Value("${sms.apikey}")
    private String apikey;

    @Value("${sms.secret}")
    private String secret;

    @Value("${sms.signId}")
    private String signId;

    @Override
    @Async("taskExecutor")
    public void sendNoticeToUser(String templateId,String content, List<Long> userIds) {
        //短信发送
        try{
            sendSms(templateId,content,userIds);
        }catch (Exception e){
            log.error("短信发送失败"+e.getMessage());
        }
    }

    @Override
    @Async("taskExecutor")
    public void sendNoticeToApply(String templateId, String content, String mobile){
        try{
            HttpClient httpClient = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost("https://api.4321.sh/sms/send");
            httpPost.addHeader("Content-Type","application/json");
            Map<String,Object> map = new HashMap<>();
            map.put("apikey",apikey);
            map.put("secret",secret);
            map.put("content",content);
            map.put("mobile",mobile);
            map.put("sign_id",signId);
            map.put("template_id",templateId);
            String json = JSON.toJSONString(map);
            log.info("开始推送短信{}", JSONObject.toJSONString(map));
            httpPost.setEntity(new StringEntity(json,"UTF-8"));
            log.info("开始调用接口入参{}", JSONObject.toJSONString(httpPost));
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            String res = EntityUtils.toString(entity);
            log.info("短信返回响应：{}",res);
        }catch (Exception e){
            log.error("短信发送失败"+e.getMessage());
        }
    }

    //发送手机短信
    private void sendSms(String templateId,String content,List<Long> userIds) throws IOException {
        List<SysUser> sysUserList = sysUserMapper.selectBatchIds(userIds);
        if(CollectionUtils.isEmpty(sysUserList)){
            log.info("查询不到用户信息，直接返回{}", JSONObject.toJSONString(userIds));
            return ;
        }
        List<String> phoneList = sysUserList.stream().filter(f-> StringUtils.isNotEmpty(f.getPhonenumber())).map(SysUser::getPhonenumber).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(phoneList)){
            log.info("查询不到手机号码，直接返回");
            return ;
        }
        HttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost("https://api.4321.sh/sms/send");
        httpPost.addHeader("Content-Type","application/json");
        Map<String,Object> map = new HashMap<>();
        map.put("apikey",apikey);
        map.put("secret",secret);
        map.put("content",content);
        map.put("mobile",String.join(",",phoneList));
        map.put("sign_id",signId);
        map.put("template_id",templateId);
        String json = JSON.toJSONString(map);
        log.info("开始推送短信{}", JSONObject.toJSONString(map));
        httpPost.setEntity(new StringEntity(json,"UTF-8"));
        log.info("开始调用接口入参{}", JSONObject.toJSONString(httpPost));
        HttpResponse response = httpClient.execute(httpPost);
        HttpEntity entity = response.getEntity();
        String res = EntityUtils.toString(entity);
        log.info("短信返回响应：{}",res);
    }
}
