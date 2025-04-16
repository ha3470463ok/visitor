package com.ruoyi.common.enums;

/**
 * 操作状态
 * 
 * @author ruoyi
 *
 */
public enum VisitorStatusEnum
{
    已提交("01", "已提交"),
    审核中("02", "审核中"),
    已审核("03", "已审核"),
    已放行("04", "已放行"),
    已完结("05", "已完结");

    private final String code;
    private final String info;

    VisitorStatusEnum(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
