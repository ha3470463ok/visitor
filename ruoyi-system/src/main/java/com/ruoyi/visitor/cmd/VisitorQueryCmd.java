package com.ruoyi.visitor.cmd;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class VisitorQueryCmd implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 申请编号*/
    private String applyCode;

    private String searchVal;

    /** 来访人姓名*/
    private String visitorName;

    /** 来访人企业*/
    private String company;

    /** 状态*/
    private String status;

    /** 01-代表被访人审批列表 02-门岗审批列表*/
    private String queryType;

    private Date startTime;

    private Date endTime;

    private String visitorType;

}
