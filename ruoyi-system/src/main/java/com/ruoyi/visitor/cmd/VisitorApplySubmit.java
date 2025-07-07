package com.ruoyi.visitor.cmd;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class VisitorApplySubmit implements Serializable {

    /**
     * 申请单ID
     */
    @NotNull(message = "申请单主键不得为空")
    private Long applyId;

    /**
     * 图片url
     */
    private String url;

    /**
     * 卡号
     */
    @NotEmpty(message = "卡号不得为空")
    @NotBlank(message = "卡号不得为空")
    private String cardNo;

}
