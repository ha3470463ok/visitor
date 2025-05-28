package com.ruoyi.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author Chen Lin
 * @date 2022.03.21  10:30 AM
 * @description
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx")
public class AppletProperties {

    @Value("appId")
    private String appid;

    @Value("secret")
    private String secret;

    @Value("templateId")
    private String templateId;

    @Value("character_string9")
    private String character_string9;

    @Value("thing2")
    private String thing2;

    @Value("time1")
    private String time1;

    @Value("thing5")
    private String thing5;

//    @Value("keyword1")
//    private String templateParam1;
//
//    @Value("keyword2")
//    private String templateParam2;
//
//    @Value("keyword3")
//    private String templateParam3;

    @Value("resultTemplateId")
    private String resultTemplateId;

    @Value("character_string13")
    private String character_string13;

    @Value("time5")
    private String time5;

    @Value("thing12")
    private String thing12;

    @Value("thing1")
    private String thing1;

}
