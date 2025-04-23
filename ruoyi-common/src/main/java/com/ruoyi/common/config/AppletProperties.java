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

    @Value("keyword1")
    private String templateParam1;

    @Value("keyword2")
    private String templateParam2;

    @Value("keyword3")
    private String templateParam3;

}
