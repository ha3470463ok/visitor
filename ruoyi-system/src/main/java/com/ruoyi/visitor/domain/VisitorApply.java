package com.ruoyi.visitor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 访客申请对象 visitor_apply
 * 
 * @author shj
 * @date 2025-04-16
 */
@Data
@ApiModel(value = "visitorApply", description = "用户实体")
public class VisitorApply implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    @TableId(value = "apply_id",type = IdType.AUTO)
    @ApiModelProperty("主键id")
    private Long applyId;

    /** 申请单编号 */
    @ApiModelProperty("申请单编号")
    @Excel(name = "申请单编号")
    private String applyCode;

    /** 来访人姓名 */
    @ApiModelProperty("来访人姓名")
    @Excel(name = "来访人姓名")
    private String visitorName;

    /** 手机号码 */
    @ApiModelProperty("手机号码")
    @Excel(name = "手机号码")
    private String mobile;

    /** 性别，0-男，1-女 */
    @ApiModelProperty("性别")
    @Excel(name = "性别，0-男，1-女")
    private Integer sex;

    /** 来访人企业 */
    @ApiModelProperty("来访人企业")
    @Excel(name = "来访人企业")
    private String company;

    /** 身份证号码 */
    @ApiModelProperty("身份证号码")
    @Excel(name = "身份证号码")
    private String idCard;

    /** 被访人手机 */
    @ApiModelProperty("被访人手机")
    @Excel(name = "被访人手机")
    private String intervieweeMobile;

    /** 被访人id */
    @ApiModelProperty("被访人id")
    @Excel(name = "被访人id")
    private Long intervieweeId;

    /** 被访人部门 */
    @ApiModelProperty("被访人部门")
    @Excel(name = "被访人部门")
    private Long intervieweeDept;

    /** 预约时间 */
    @ApiModelProperty("预约时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "预约时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date appointmentTime;

    /** 来访人数 */
    @ApiModelProperty("来访人数")
    @Excel(name = "来访人数")
    private Integer visitorNumber;

    /** 来访事由 */
    @ApiModelProperty("来访事由")
    @Excel(name = "来访事由")
    private String reason;

    /** 携带物品 */
    @ApiModelProperty("携带物品")
    @Excel(name = "携带物品")
    private String belongings;

    /** 审批状态（00-驳回，01-已提交，02-审核中，03-已审核，04-已完结） */
    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("主管次序")
    private Integer managerIndex;

    @ApiModelProperty("主管id")
    private String managerId;

    @ApiModelProperty("openId")
    private String openId;

    @ApiModelProperty("访问类型")
    private String visitorType;

    @ApiModelProperty("总经理id")
    private String leaderId;

    @ApiModelProperty("是否进入车间办公室")
    private Boolean intoFlag;


}
