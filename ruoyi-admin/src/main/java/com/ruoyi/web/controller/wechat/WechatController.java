package com.ruoyi.web.controller.wechat;

import com.ruoyi.common.annotation.Anonymous;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wechat")
public class WechatController {

    @Anonymous
    @GetMapping("test")
    public String test(){
        return "http://test.ironmanapi.com:8019/customer-api/wechat/user/subscribe/callBack->hongbang_change";
    }

    // 接收微信服务器推送的消息
    @Anonymous
    @RequestMapping(value = "/message", method = RequestMethod.POST)
    public String receiveMessage(@RequestBody String requestBody,
                                 @RequestParam(name = "signature", required = false) String signature,
                                 @RequestParam(name = "timestamp", required = false) String timestamp,
                                 @RequestParam(name = "nonce", required = false) String nonce,
                                 @RequestParam(name = "echostr", required = false) String echostr) {
        System.out.println("收到消息======================"+requestBody);
        System.out.println("signature======================"+signature);
        System.out.println("timestamp======================"+timestamp);
        System.out.println("nonce======================"+nonce);
        System.out.println("echostr======================"+echostr);
        // 处理接收到的消息
        return "success";
    }
}
