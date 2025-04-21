package com.ruoyi.visitor.cmd;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
@Data
public class VisitorApplyAudit implements Serializable {

    /**
     * 申请单ID
     */
    @NotNull(message = "申请单主键不得为空")
    private Long applyId;

    /**
     * 审核类型 01-受访人，02-主管
     */
    @NotNull(message = "审核类型不得为空")
    private String type;

    /**
     * 审批状态
     * false-不同意 true-同意
     */
    @NotNull(message = "审核状态不得为空")
    private Boolean reviewStatus;

    /**
     * 审批意见
     */
    private String reviewComment;

}
