package com.ruoyi.visitor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class VisitorApplyReview implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键id*/
    @TableId(value = "reviewId",type = IdType.AUTO)
    private Long reviewId;

    /** 申请id*/
    private Long applyId;

    /** 审核类型*/
    private String reviewType;

    /** 被受访人id*/
    private Long intervieweeId;

    /** 被访人审批状态*/
    private Boolean intervieweeStatus;

    /** 被受访人审核意见*/
    private String intervieweeComment;

    /** 版本号*/
    private Integer version;

    /** 备注*/
    private String remark;

    /** 创建人*/
    private String createBy;

    /** 创建时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
