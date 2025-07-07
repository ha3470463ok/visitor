package com.ruoyi.visitor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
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

    @TableField(exist = false)
    private String typeCn;

    /** 门岗人员id*/
    private String doormanUserId;

    @TableField(exist = false)
    private String doormanUserName;

    /** 照片路径*/
    private String url;

    private String cardNo;

    /** 创建时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
