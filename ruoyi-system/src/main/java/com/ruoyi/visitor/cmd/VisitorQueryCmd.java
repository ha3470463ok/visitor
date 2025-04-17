package com.ruoyi.visitor.cmd;

import lombok.Data;

import java.io.Serializable;

@Data
public class VisitorQueryCmd implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 申请编号*/
    private String applyCode;

    /** 来访人姓名*/
    private String visitorName;

    /** 来访人企业*/
    private String company;

    /** 状态*/
    private String status;

}
