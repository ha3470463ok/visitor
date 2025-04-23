package com.ruoyi.common.constant;

/**
 * description redis key
 * company
 * @author
 * @date 2022/11/9 12:51
 */
public enum RedisKey {


    /**
     * 公众号token
     */
    APPLET_TOKEN("A:T:%s",1),


    ;

    private final String keyPattern;
    private final Integer version;

    RedisKey(String keyPattern, Integer version) {
        this.version = version;
        this.keyPattern = keyPattern;
    }

    public String format(Object... args) {
        return "V:" + version + ":" + String.format(keyPattern, args);
    }


}
