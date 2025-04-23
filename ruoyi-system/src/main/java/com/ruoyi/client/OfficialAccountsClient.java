package com.ruoyi.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 启动类
 *
 * @author admin
 * @date 2022/11/13 16:05
 */
@Component
@FeignClient(name="official-client",url="${wx.url}")
public interface OfficialAccountsClient {

    /**
     * 获取公众号token
     * @param appId
     * @param secret
     * @param grantType
     * @return
     */
    @GetMapping("/cgi-bin/token")
    String cgiBinToken(@RequestParam("appid") String appId,
                       @RequestParam("secret") String secret,
                       @RequestParam("grant_type") String grantType);

    /**
     * 模板消息推送
     * @param access_token
     * @param sendBody
     * @return
     */
    @PostMapping("/cgi-bin/message/template/send?access_token={access_token}")
    String sendMessage(@PathVariable("access_token") String access_token,
                       @RequestBody Map<String, Object> sendBody);

}
