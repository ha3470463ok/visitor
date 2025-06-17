package com.ruoyi.visitor.cmd;

import lombok.Data;

import javax.validation.constraints.NotBlank;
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
    @NotNull(message = "上传照片不得为空")
    @NotBlank(message = "上传照片不得为空")
    private String url;

}
