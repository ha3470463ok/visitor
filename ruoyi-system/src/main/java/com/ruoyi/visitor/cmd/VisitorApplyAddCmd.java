package com.ruoyi.visitor.cmd;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 访客申请对象 visitor_apply
 * 
 * @author shj
 * @date 2025-04-16
 */
@Data
@ApiModel(value = "UserEntity", description = "用户实体")
public class VisitorApplyAddCmd implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 来访人姓名 */
    @ApiModelProperty("来访人姓名")
    @NotEmpty(message = "来访人姓名不得为空！")
    @NotNull(message = "来访人姓名不得为空！")
    private String visitorName;

    /** 手机号码 */
    @ApiModelProperty("联系方式")
    @NotEmpty(message = "联系方式不得为空！")
    @NotNull(message = "联系方式不得为空！")
    private String mobile;

    /** 性别，0-男，1-女 */
    @ApiModelProperty("性别")
    private Integer sex;

    /** 来访人企业 */
    @ApiModelProperty("所在公司")
    @NotEmpty(message = "所在公司不得为空！")
    @NotNull(message = "所在公司不得为空！")
    private String company;

    /** 身份证号码 */
    @ApiModelProperty("证件号码")
    @NotEmpty(message = "证件号码不得为空！")
    @NotNull(message = "证件号码不得为空！")
    private String idCard;

    /** 被访人手机 */
    @ApiModelProperty("被访人联系方式")
    @NotEmpty(message = "被访人联系方式不得为空！")
    @NotNull(message = "被访人联系方式不得为空！")
    private String intervieweeMobile;

    /** 被访人id */
    @ApiModelProperty("被访人姓名")
    @NotNull(message = "被访人姓名不得为空！")
    private Long intervieweeId;

    /** 被访人部门 */
    @ApiModelProperty("被访人部门")
    private Long intervieweeDept;

    /** 预约时间 */
    @ApiModelProperty("预约时间")
    @NotNull(message = "预约时间不得为空！")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date appointmentTime;

    /** 来访人数 */
    @ApiModelProperty("来访人数")
    @NotNull(message = "来访人数不得为空！")
    private Integer visitorNumber;

    /** 来访事由 */
    @ApiModelProperty("来访事由")
    @NotNull(message = "来访事由不得为空！")
    @NotBlank(message = "来访事由不得为空！")
    private String reason;

    /** 携带物品 */
    @ApiModelProperty("携带物品")
    @NotNull(message = "携带物品不得为空！")
    @NotBlank(message = "携带物品不得为空！")
    private String belongings;

    @ApiModelProperty("备注")
    private String remark;

    /** 微信公众号code*/
    @ApiModelProperty("wechatCode")
    private String wechatCode;

    @NotBlank(message = "来访类型不得为空！")
    @NotNull(message = "来访类型不得为空！")
    private String visitorType;

    @NotNull(message = "是否进入车间办公室不得为空！")
    private Boolean intoFlag;

}
