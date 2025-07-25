package com.ruoyi.common.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 操作状态
 * 
 * @author ruoyi
 *
 */
public enum VisitorStatusEnum
{
    驳回("00","驳回"),
    已提交("01", "已提交"),
    审核中("02", "经理审核中"),
    总经理审核("0201","GM审核中"),
    已审核("03", "已审核"),
    已放行("04", "已放行"),
    已完结("05", "已完结"),
    已废弃("06", "已废弃"),
    自动关闭("07", "自动关闭");

    private final String code;
    private final String desc;

    VisitorStatusEnum(String code, String info)
    {
        this.code = code;
        this.desc = info;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return desc;
    }

    public static VisitorStatusEnum getByCode(String code) {
        return Arrays.stream(values()).filter(e -> Objects.equals(e.getCode(), code)).findFirst().orElse(null);
    }

    public static String getDescByCode(String code) {
        return getDescByCode(code, null);
    }

    public static String getDescByCode(String code, String defaultStr) {
        return Arrays.stream(values())
                .filter(e -> Objects.equals(e.getCode(), code))
                .findFirst()
                .map(VisitorStatusEnum::getInfo).orElse(defaultStr);
    }
}
