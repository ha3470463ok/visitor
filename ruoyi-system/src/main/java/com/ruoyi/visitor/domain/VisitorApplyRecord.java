package com.ruoyi.visitor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class VisitorApplyRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 记录主键*/
    @TableId(value = "record_id",type = IdType.AUTO)
    private Long recordId;

    /** 申请人id*/
    private Long applyId;

    /** 进出标志：0-进 1-出*/
    private String type;

    /** 门岗人员id*/
    private String doormanUserId;

    /** 照片路径*/
    private String url;

    /** 创建时间*/
    private Date createTime;

}
