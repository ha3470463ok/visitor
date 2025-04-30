package com.ruoyi.visitor.cmd;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
public class VisitorApplyReviewQueryCmd implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 申请主键*/
    @NotNull(message = "申请单主键不得为空")
    @NotBlank(message = "申请单主键不得为空")
    private String applyId;

}
