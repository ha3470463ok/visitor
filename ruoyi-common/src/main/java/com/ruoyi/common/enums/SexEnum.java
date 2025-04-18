package com.ruoyi.common.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 操作状态
 * 
 * @author ruoyi
 *
 */
public enum SexEnum
{
    男(0, "男"),
    女(1, "女"),
    未知(null,"未知");

    private final Integer code;
    private final String desc;

    SexEnum(Integer code, String info)
    {
        this.code = code;
        this.desc = info;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return desc;
    }

    public static SexEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(e -> Objects.equals(e.getCode(), code)).findFirst().orElse(null);
    }

    public static String getDescByCode(Integer code) {
        return getDescByCode(code, null);
    }

    public static String getDescByCode(Integer code, String defaultStr) {
        return Arrays.stream(values())
                .filter(e -> Objects.equals(e.getCode(), code))
                .findFirst()
                .map(SexEnum::getInfo).orElse(defaultStr);
    }
}
