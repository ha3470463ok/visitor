package com.ruoyi.visitor.service.impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.config.AppletProperties;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.WeChatTemplateMsg;
import com.ruoyi.common.core.domain.model.WechatSend;
import com.ruoyi.common.enums.SexEnum;
import com.ruoyi.common.enums.VisitorStatusEnum;
import com.ruoyi.common.exception.BusinessException;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.*;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysDeptMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysUserPostMapper;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.MessageSendService;
import com.ruoyi.system.service.wechat.IWechatService;
import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.cmd.VisitorApplyAudit;
import com.ruoyi.visitor.cmd.VisitorApplySubmit;
import com.ruoyi.visitor.cmd.VisitorQueryCmd;
import com.ruoyi.visitor.convert.VisitorApplyConvert;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.domain.VisitorApplyRecord;
import com.ruoyi.visitor.domain.VisitorApplyReview;
import com.ruoyi.visitor.mapper.VisitorApplyMapper;
import com.ruoyi.visitor.mapper.VisitorApplyRecordMapper;
import com.ruoyi.visitor.mapper.VisitorApplyReviewMapper;
import com.ruoyi.visitor.service.IVisitorApplyService;
import com.ruoyi.visitor.vo.VisitorApplyVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 访客申请Service业务层处理
 * 
 * @author shj
 * @date 2025-04-16
 */
@Service
@Slf4j
public class VisitorApplyServiceImpl extends ServiceImpl<VisitorApplyMapper,VisitorApply> implements IVisitorApplyService {

    @Resource
    private VisitorApplyMapper visitorApplyMapper;

    @Resource
    private VisitorApplyReviewMapper visitorApplyReviewMapper;

    @Resource
    private VisitorApplyRecordMapper visitorApplyRecordMapper;

    @Resource
    private VisitorApplyConvert visitorApplyConvert;

    @Resource
    private SysDeptMapper sysDeptMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private RedisHelper redisHelper;

    @Resource
    private SysUserPostMapper sysUserPostMapper;

    @Resource
    private IWechatService wechatService;

    @Resource
    private AppletProperties appletProperties;

    @Resource
    private IWechatService iWechatService;

    @Value("${qr.doorDetailUrl}")
    private String doorDetailUrl;

    @Value("${qr.prefixUrl}")
    private String prefixUrl;

    @Value("${sms.resultTemplateId}")
    private String resultTemplateId;

    @Value("${sms.auditTemplateId}")
    private String auditTemplateId;

    @Resource
    private MessageSendService messageSendService;

    @Resource
    private ISysConfigService configService;

    /**
     * 查询访客申请
     *
     * @param applyId 访客申请主键
     * @return 访客申请
     */
    @Override
    public VisitorApplyVo selectVisitorApplyByApplyId(Long applyId) {
        VisitorApply visitorApply = visitorApplyMapper.selectById(applyId);
        VisitorApplyVo visitorApplyVo = visitorApplyConvert.doToVo(visitorApply);
        SysUser sysUser = sysUserMapper.selectUserById(visitorApplyVo.getIntervieweeId());
        if(ObjectUtils.isNotEmpty(sysUser)){
            visitorApplyVo.setIntervieweeName(sysUser.getNickName());
            SysDept sysDept = sysDeptMapper.selectDeptById(sysUser.getDeptId());
            visitorApplyVo.setIntervieweeDeptName(sysDept.getDeptName());
        }
        if(ObjectUtils.isNotEmpty(visitorApplyVo.getSex())){
            visitorApplyVo.setSexCn(SexEnum.getDescByCode(visitorApplyVo.getSex()));
        }
        if(StringUtils.isNotEmpty(visitorApplyVo.getVisitorType())){
            visitorApplyVo.setVisitorTypeCn(DictUtils.getDictLabel("visitor_type",visitorApplyVo.getVisitorType()));
        }
        visitorApplyVo.setIntoFlagCn(Boolean.TRUE.equals(visitorApplyVo.getIntoFlag())?"是":"否");
        return visitorApplyVo;
    }

    /**
     * 查询访客申请列表
     *
     * @param cmd 访客申请
     * @return 访客申请
     */
    @Override
    public List<VisitorApply> selectVisitorApplyList(VisitorQueryCmd cmd) {
        Long userId;
        Boolean adminFlag;
        try{
            userId = SecurityUtils.getUserId();
            adminFlag = SecurityUtils.isAdmin(userId);
        }catch (Exception e){
            userId = 0L;
            adminFlag = Boolean.FALSE;
        }
        if(ObjectUtils.isNotEmpty(cmd.getStartTime())){
            cmd.setStartTime(DateUtil.beginOfDay(cmd.getStartTime()));
        }
        if(ObjectUtils.isNotEmpty(cmd.getEndTime())){
            cmd.setEndTime(DateUtil.endOfDay(cmd.getEndTime()));
        }
        List<VisitorApply> list = visitorApplyMapper.selectApplyListByMine(adminFlag,userId,cmd);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list;
    }

    @Override
    public List<VisitorApplyVo> getVisitorApplyVos(List<VisitorApply> list) {
        Long userId = SecurityUtils.getUserId();
        Boolean adminFlag = SecurityUtils.isAdmin(userId);
        //List<SysUser> sysUserPostList = sysUserPostMapper.selectListByPost("manager");
        List<VisitorApplyVo> resultList = visitorApplyConvert.dosToVos(list);
        resultList.forEach(e -> {
            e.setStatusCn(VisitorStatusEnum.getDescByCode(e.getStatus()));
            e.setVisitorTypeCn(DictUtils.getDictLabel("visitor_type",e.getVisitorType()));
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                e.setIntervieweeName(sysUser.getNickName());
            }
            if(VisitorStatusEnum.已提交.getCode().equals(e.getStatus())){
                e.setNextApprover(sysUser.getNickName());
            }else if(VisitorStatusEnum.审核中.getCode().equals(e.getStatus())){
                if(ObjectUtils.isNotEmpty(e.getManagerId())){
                    SysUser managerSysUser = sysUserMapper.selectUserById(Long.valueOf(e.getManagerId().split(",")[e.getManagerIndex()]));
                    e.setNextApprover(managerSysUser.getNickName());
                }
            }else if(VisitorStatusEnum.总经理审核.getCode().equals(e.getStatus())){
                if(ObjectUtils.isNotEmpty(e.getLeaderId())){
                    SysUser leaderSysUser = sysUserMapper.selectUserById(Long.valueOf(e.getLeaderId()));
                    e.setNextApprover(leaderSysUser.getNickName());
                }
            }else if(VisitorStatusEnum.已审核.getCode().equals(e.getStatus())||VisitorStatusEnum.已放行.getCode().equals(e.getStatus())){
                e.setNextApprover("门岗");
            }
            e.setSexCn(SexEnum.getDescByCode(e.getSex()));
            if(adminFlag){
                e.setIntervieweeFlag(Boolean.TRUE);
                e.setManagerFlag(Boolean.TRUE);
                e.setDoormanFlag(Boolean.TRUE);
                e.setLeaderFlag(Boolean.TRUE);
            }else{
                e.setIntervieweeFlag(e.getIntervieweeId().intValue()==userId.intValue()?Boolean.TRUE:Boolean.FALSE);
                if(ObjectUtils.isNotEmpty(e.getManagerId())){
                    e.setManagerFlag(Long.valueOf(e.getManagerId().split(",")[e.getManagerIndex()]).intValue()==userId.intValue()?Boolean.TRUE:Boolean.FALSE);
                }
                if(SecurityUtils.hasRole("door")){
                    e.setDoormanFlag(Boolean.TRUE);
                }else{
                    e.setDoormanFlag(Boolean.FALSE);
                }
                if (StringUtils.isNotEmpty(e.getLeaderId())){
                    e.setLeaderFlag(Integer.valueOf(e.getLeaderId()).intValue()==userId.intValue()?Boolean.TRUE:Boolean.FALSE);
                }
            }
        });
        return resultList;
    }

    /**
     * 新增访客申请
     *
     * @param cmd 访客申请
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertVisitorApply(VisitorApplyAddCmd cmd) {
        //如果大于3人则需总经理审核
//        if(cmd.getVisitorNumber().intValue() > 3){
//            String configString = configService.selectConfigByKey("team_visitor");
//            if(!Arrays.asList(configString.split(",")).contains(cmd.getVisitorType())){
//                SysConfig sysConfig = new SysConfig();
//                sysConfig.setConfigKey("team_visitor");
//                List<SysConfig> sysConfigList = configService.selectConfigList(sysConfig);
//                throw new RuntimeException("来访人数大于3的时候应选择来访类型为"+sysConfigList.get(0).getRemark());
//            }
//        }
        VisitorApply visitorApply = visitorApplyConvert.cmdToDo(cmd);
        visitorApply.setCreateTime(DateUtils.getNowDate());
        RedisAtomicLong entityIdCounter = new RedisAtomicLong("com.ruoyi.visitor." + DateUtil.format(new Date(), "yyyy-MM-dd"), redisTemplate.getConnectionFactory());
        entityIdCounter.expire(1, TimeUnit.DAYS);
        Long counter = entityIdCounter.incrementAndGet();
        String applyCode = "FK"+ DateUtil.format(new Date(), "yyyyMMdd") + String.format("%04d", counter);
        visitorApply.setApplyCode(applyCode);
        visitorApply.setStatus(VisitorStatusEnum.已提交.getCode());
        SysUser sysUser = sysUserMapper.selectUserById(cmd.getIntervieweeId());
        if (ObjectUtils.isNotEmpty(sysUser)) {
            visitorApply.setIntervieweeMobile(sysUser.getPhonenumber());
            visitorApply.setIntervieweeDept(sysUser.getDeptId());
            //不进入车间办公室直接受访者审批即可
            if(cmd.getIntoFlag()){
                SysDept sysDept = sysDeptMapper.selectDeptById(sysUser.getDeptId());
                //人数大于3并且不是供应商或者施工需要GM审核
                //判断如果受访人是部门leader，根据人数是否大于3，如果3人以内则直接不需要赋值主管
                if(cmd.getVisitorNumber().intValue() > 3){
                    String configString = configService.selectConfigByKey("team_visitor");
                    if(!Arrays.asList(configString.split(",")).contains(cmd.getVisitorType())){
                        SysDept parentSysDept = sysDeptMapper.selectDeptById(sysDept.getParentId());
                        if(ObjectUtils.isNotEmpty(parentSysDept)){
                            visitorApply.setLeaderId(parentSysDept.getLeader());
                        }
                    }
                }
                if(ObjectUtils.isNotEmpty(sysDept)&&ObjectUtils.isNotEmpty(sysDept.getLeader())){
                    //判断如果受访人是部门leader，根据人数是否大于3，如果3人以内则直接不需要赋值主管
                    List<Long> leaderList = Arrays.asList(sysDept.getLeader().split(",")).stream().map(Long::new).collect(Collectors.toList());
                    if(!leaderList.contains(cmd.getIntervieweeId())){
                        visitorApply.setManagerId(sysDept.getLeader());
                    }
                    //visitorApply.setManagerId(Integer.valueOf(sysDept.getLeader()).intValue() == cmd.getIntervieweeId().intValue() ? null : sysDept.getLeader());
                }
            }
        }
        //向被访人推送消息
        messageSendService.sendNoticeToUser(auditTemplateId,"访客"+cmd.getVisitorName()+"提交了一条预约申请，编号为"+applyCode+"请及时审核！", Arrays.asList(cmd.getIntervieweeId()));
//        WechatSend wechatSend = new WechatSend();
//        if(StringUtils.isNotEmpty(sysUser.getOpenId())){
//            wechatSend.setOpenId(sysUser.getOpenId());
//            Map<String, WeChatTemplateMsg> map = new HashMap<>();
//            map.put(appletProperties.getCharacter_string9(), new WeChatTemplateMsg(applyCode, null));
//            map.put(appletProperties.getThing2(), new WeChatTemplateMsg(cmd.getVisitorName(), null));
//            map.put(appletProperties.getTime1(), new WeChatTemplateMsg(DateUtil.format(cmd.getAppointmentTime(), "yyyy年MM月dd日"), null));
//            map.put(appletProperties.getThing5(), new WeChatTemplateMsg(sysUser == null ? Strings.EMPTY :sysUser.getNickName(), null));
//            wechatSend.setMessage(JSONObject.toJSONString(map));
//            wechatService.sendMsg(wechatSend,appletProperties.getTemplateId());
//        }
        //获取openId
//        if(StringUtils.isNotEmpty(cmd.getWechatCode())){
//            try{
//                JSONObject sessionKeyOpenId = iWechatService.getSessionKeyOrOpenId(cmd.getWechatCode());
//                String openId = sessionKeyOpenId.getString("openid");
//                if(StringUtils.isEmpty(openId)){
//                    throw new RuntimeException("授权超时");
//                }
//                visitorApply.setOpenId(openId);
//            }catch (Exception e){
//                throw new RuntimeException(e.getMessage());
//            }
//        }
        return visitorApplyMapper.insert(visitorApply);
    }

    /**
     * 修改访客申请
     *
     * @param visitorApply 访客申请
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateVisitorApply(VisitorApply visitorApply) {
        return visitorApplyMapper.updateById(visitorApply);
    }

    /**
     * 批量删除访客申请
     *
     * @param applyIds 需要删除的访客申请主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteVisitorApplyByApplyIds(Long[] applyIds) {
        return visitorApplyMapper.deleteBatchIds(Arrays.asList(applyIds));
    }

    /**
     * 删除访客申请信息
     *
     * @param applyId 访客申请主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteVisitorApplyByApplyId(Long applyId) {
        return visitorApplyMapper.deleteById(applyId);
    }

    /**
     * 预约单审批
     *
     * @param cmd
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(VisitorApplyAudit cmd) {
        Long userId = SecurityUtils.getUserId();
        VisitorApply visitorApplyDb = visitorApplyMapper.selectById(cmd.getApplyId());
        if (ObjectUtils.isEmpty(visitorApplyDb)) {
            throw new RuntimeException("查询不到预约单申请信息");
        }
        if ("01".equals(cmd.getType())) {
            //受访人审批流程中
            Integer currentVersion = redisHelper.hGet("com.ruoyi.visitor.applyVersion", String.valueOf(cmd.getApplyId()), Integer.class) == null
                    ? 1 : redisHelper.hGet("com.ruoyi.visitor.applyVersion", String.valueOf(cmd.getApplyId()), Integer.class);
            if (!cmd.getReviewStatus()) {
                //不同意直接驳回
                if (StringUtils.isEmpty(cmd.getReviewComment())) {
                    throw new RuntimeException("审核状态为驳回的时候必须填写审核意见");
                }
                visitorApplyDb.setStatus(VisitorStatusEnum.驳回.getCode());
                //推送公众号消息
                redisHelper.hPut("com.ruoyi.visitor.applyVersion", String.valueOf(cmd.getApplyId()), currentVersion + 1);
                messageSendService.sendNoticeToApply(resultTemplateId,"尊敬的访客您好，您提交的访客编号为"+visitorApplyDb.getApplyCode()+"已被驳回！",visitorApplyDb.getMobile());
            } else {
                //向主管发送消息提示
                //SysUser intervieweeUser = sysUserMapper.selectUserById(visitorApplyDb.getIntervieweeId());
                if (ObjectUtils.isNotEmpty(visitorApplyDb.getManagerId())){
                    SysUser managerUser = sysUserMapper.selectUserById(Long.valueOf(visitorApplyDb.getManagerId().split(",")[visitorApplyDb.getManagerIndex()]));
                    if(ObjectUtils.isNotEmpty(managerUser)){
                        //同意流转给主管
                        visitorApplyDb.setStatus(VisitorStatusEnum.审核中.getCode());
                        messageSendService.sendNoticeToUser(auditTemplateId,"访客"+visitorApplyDb.getVisitorName()+"提交了一条预约申请，编号为"+visitorApplyDb.getApplyCode()+"请及时审核！", Arrays.asList(Long.valueOf(visitorApplyDb.getManagerId().split(",")[visitorApplyDb.getManagerIndex()])));
//                        WechatSend wechatSend = new WechatSend();
//                        if(StringUtils.isNotEmpty(managerUser.getOpenId())){
//                            wechatSend.setOpenId(managerUser.getOpenId());
//                            Map<String, WeChatTemplateMsg> map = new HashMap<>();
//                            map.put(appletProperties.getCharacter_string9(), new WeChatTemplateMsg(visitorApplyDb.getApplyCode(), null));
//                            map.put(appletProperties.getThing2(), new WeChatTemplateMsg(visitorApplyDb.getVisitorName(), null));
//                            map.put(appletProperties.getTime1(), new WeChatTemplateMsg(DateUtil.format(visitorApplyDb.getAppointmentTime(), "yyyy年MM月dd日"), null));
//                            map.put(appletProperties.getThing5(), new WeChatTemplateMsg(intervieweeUser == null ? Strings.EMPTY :intervieweeUser.getNickName(), null));
//                            wechatSend.setMessage(JSONObject.toJSONString(map));
//                            wechatService.sendMsg(wechatSend,appletProperties.getTemplateId());
//                        }
                    }else{
                        visitorApplyDb.setStatus(VisitorStatusEnum.已审核.getCode());
                        //本地生成一个二维码推送给访客
                        String filePath = RuoYiConfig.getProfile();
                        File file = new File(filePath+"/qr/"+visitorApplyDb.getApplyCode().substring(2,6)+File.separator+visitorApplyDb.getApplyCode().substring(6,8)+File.separator+visitorApplyDb.getApplyCode().substring(8,10));
                        if(!file.exists()){
                            file.mkdirs();
                        }
                        QRCodeGenerator.generateQRCode(doorDetailUrl+"?applyId="+cmd.getApplyId(),file+File.separator+visitorApplyDb.getApplyCode()+".png",400,400);
                        //消息推送
                        //sendQrToVisitor(visitorApplyDb);
                        messageSendService.sendNoticeToApply(resultTemplateId,"尊敬的访客您好，您提交的访客编号为"+visitorApplyDb.getApplyCode()+"已审批通过！",visitorApplyDb.getMobile());
                    }
                }else{
                    if(StringUtils.isEmpty(visitorApplyDb.getLeaderId())){
                        visitorApplyDb.setStatus(VisitorStatusEnum.已审核.getCode());
                        //本地生成一个二维码推送给访客
                        String filePath = RuoYiConfig.getProfile();
                        File file = new File(filePath+"/qr/"+visitorApplyDb.getApplyCode().substring(2,6)+File.separator+visitorApplyDb.getApplyCode().substring(6,8)+File.separator+visitorApplyDb.getApplyCode().substring(8,10));
                        if(!file.exists()){
                            file.mkdirs();
                        }
                        QRCodeGenerator.generateQRCode(doorDetailUrl+"?applyId="+cmd.getApplyId(),file+File.separator+visitorApplyDb.getApplyCode()+".png",400,400);
                        //消息推送
                        //sendQrToVisitor(visitorApplyDb);
                        messageSendService.sendNoticeToApply(resultTemplateId,"尊敬的访客您好，您提交的访客编号为"+visitorApplyDb.getApplyCode()+"已审批通过！", visitorApplyDb.getMobile());
                    }else{
                        visitorApplyDb.setStatus(VisitorStatusEnum.总经理审核.getCode());
                        messageSendService.sendNoticeToUser(auditTemplateId,"访客"+visitorApplyDb.getVisitorName()+"提交了一条预约申请，编号为"+visitorApplyDb.getApplyCode()+"请及时审核！", Arrays.asList(Long.valueOf(visitorApplyDb.getLeaderId())));
                    }
                }
            }
            VisitorApplyReview visitorApplyReview = new VisitorApplyReview();
            visitorApplyReview.setApplyId(cmd.getApplyId());
            //类型被访人
            visitorApplyReview.setReviewType("01");
            visitorApplyReview.setIntervieweeId(userId);
            visitorApplyReview.setIntervieweeStatus(cmd.getReviewStatus());
            visitorApplyReview.setIntervieweeComment(cmd.getReviewComment());
            visitorApplyReview.setVersion(currentVersion);
            visitorApplyReview.setCreateBy(String.valueOf(userId));
            visitorApplyReview.setCreateTime(new Date());
            visitorApplyReviewMapper.insert(visitorApplyReview);
        } else if ("02".equals(cmd.getType())) {
            // 主管审批暂时不用这段逻辑，直接提交
            if (!cmd.getReviewStatus()) {
                //不同意直接驳回给被访人
                if (StringUtils.isEmpty(cmd.getReviewComment())) {
                    throw new RuntimeException("审核状态为驳回的时候必须填写审核意见");
                }
                visitorApplyDb.setStatus(VisitorStatusEnum.已提交.getCode());
            } else {
                visitorApplyDb.setStatus(VisitorStatusEnum.已审核.getCode());
            }
        } else {
            throw new RuntimeException("审核人员未知");
        }
        return visitorApplyMapper.updateById(visitorApplyDb);
    }

    /**
     * 推送二维码消息给访客
     * @param visitorApplyDb
     */
    private void sendQrToVisitor(VisitorApply visitorApplyDb) {
        WechatSend wechatSend = new WechatSend();
        String openId = visitorApplyDb.getOpenId();
        if (StringUtils.isNotEmpty(openId)) {
            SysUser intervieweeUser = sysUserMapper.selectUserById(visitorApplyDb.getIntervieweeId());
            wechatSend.setOpenId(openId);
            wechatSend.setUrl(prefixUrl + StringUtils.format("{}", DateUtils.datePath()) + File.separator + visitorApplyDb.getApplyCode() + ".png");
            Map<String, WeChatTemplateMsg> map = new HashMap<>();
            map.put(appletProperties.getCharacter_string13(), new WeChatTemplateMsg(visitorApplyDb.getApplyCode(), null));
            map.put(appletProperties.getThing2(), new WeChatTemplateMsg(visitorApplyDb.getVisitorName(), null));
            map.put(appletProperties.getTime5(), new WeChatTemplateMsg(DateUtil.format(visitorApplyDb.getAppointmentTime(), "yyyy年MM月dd日"), null));
            map.put(appletProperties.getThing12(), new WeChatTemplateMsg(intervieweeUser == null ? Strings.EMPTY :intervieweeUser.getNickName(), null));
            map.put(appletProperties.getThing1(), new WeChatTemplateMsg(VisitorStatusEnum.已审核.getInfo(), null));
            wechatSend.setMessage(JSONObject.toJSONString(map));
            wechatService.sendMsg(wechatSend,appletProperties.getResultTemplateId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int scanQrForAllow(VisitorApplySubmit visitorApplySubmit) {
        Long userId;
        try{
            userId = SecurityUtils.getUserId();
        }catch (Exception e){
            userId = 0L;
        }
        VisitorApply visitorApplyDb = visitorApplyMapper.selectById(visitorApplySubmit.getApplyId());
        if (ObjectUtils.isEmpty(visitorApplyDb)) {
            throw new RuntimeException("查询不到预约单记录信息");
        }
        VisitorApplyRecord visitorApplyRecord = new VisitorApplyRecord();
        visitorApplyRecord.setApplyId(visitorApplyDb.getApplyId());
        visitorApplyRecord.setDoormanUserId(String.valueOf(userId));
        visitorApplyRecord.setCreateTime(new Date());
        if (VisitorStatusEnum.已审核.getCode().equals(visitorApplyDb.getStatus())) {
            // 校验当前时间是否在预约时间之后
            if(visitorApplyDb.getAppointmentTime().after(new Date())||DateUtil.endOfDay(visitorApplyDb.getAppointmentTime()).before(new Date())){
                throw new RuntimeException("当前时间不在预约单批准时间范围内，请在"+DateUtil.format(visitorApplyDb.getAppointmentTime(),"yyyy-MM-dd HH:mm:ss")+"至"+DateUtil.format(DateUtil.endOfDay(visitorApplyDb.getAppointmentTime()),"yyyy-MM-dd HH:mm:ss")+"放行！");
            }
            visitorApplyDb.setStatus(VisitorStatusEnum.已放行.getCode());
            // 0-进 1-出
            visitorApplyRecord.setType("0");
            visitorApplyRecord.setCardNo(visitorApplySubmit.getCardNo());
        } else if (VisitorStatusEnum.已放行.getCode().equals(visitorApplyDb.getStatus())) {
            visitorApplyDb.setStatus(VisitorStatusEnum.已完结.getCode());
            visitorApplyRecord.setType("1");
            //核对进出卡号是否一致
            List<VisitorApplyRecord> visitorApplyRecordList = visitorApplyRecordMapper.selectList(
                    new LambdaQueryWrapper<VisitorApplyRecord>()
                            .eq(VisitorApplyRecord::getApplyId,visitorApplySubmit.getApplyId())
                            .eq(VisitorApplyRecord::getType,0).orderByDesc(VisitorApplyRecord::getCreateTime));
            if(CollectionUtils.isEmpty(visitorApplyRecordList)){
                throw new RuntimeException("查询不到该申请单的入场信息");
            }
            VisitorApplyRecord firstRecord = visitorApplyRecordList.get(0);
            if(StringUtils.isEmpty(firstRecord.getCardNo())){
                throw new RuntimeException("查询不到该申请单的入场卡号");
            }
            if(!firstRecord.getCardNo().equals(visitorApplySubmit.getCardNo())){
                throw new RuntimeException("该申请单出场卡号和入场卡号不一致");
            }
            visitorApplyRecord.setCardNo(visitorApplySubmit.getCardNo());
        } else{
            throw new RuntimeException("当前申请单状态异常");
        }
        visitorApplyRecordMapper.insert(visitorApplyRecord);
        return visitorApplyMapper.updateById(visitorApplyDb);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(VisitorApplySubmit cmd) throws IOException {
        Long userId = SecurityUtils.getUserId();
        VisitorApply visitorApplyDb = visitorApplyMapper.selectById(cmd.getApplyId());
        if (ObjectUtils.isEmpty(visitorApplyDb)) {
            throw new RuntimeException("查询不到预约单记录信息");
        }
        VisitorApplyReview visitorApplyReview = new VisitorApplyReview();
        //判断是否需要总经理签字
        if(StringUtils.isEmpty(visitorApplyDb.getLeaderId())){
            if(visitorApplyDb.getManagerIndex()+1 == visitorApplyDb.getManagerId().split(",").length){
                visitorApplyDb.setStatus(VisitorStatusEnum.已审核.getCode());
                messageSendService.sendNoticeToApply(resultTemplateId,"尊敬的访客您好，您提交的访客编号为"+visitorApplyDb.getApplyCode()+"已审批通过！", visitorApplyDb.getMobile());
                //本地生成一个二维码推送给访客
                String filePath = RuoYiConfig.getProfile();
                File file = new File(filePath+"/qr/"+visitorApplyDb.getApplyCode().substring(2,6)+File.separator+visitorApplyDb.getApplyCode().substring(6,8)+File.separator+visitorApplyDb.getApplyCode().substring(8,10));
                if(!file.exists()){
                    file.mkdirs();
                }
                QRCodeGenerator.generateQRCode(doorDetailUrl+"?applyId="+cmd.getApplyId(),file+File.separator+visitorApplyDb.getApplyCode()+".png",400,400);
            }else{
                int index = visitorApplyDb.getManagerIndex()+1;
                visitorApplyDb.setManagerIndex(index);
                messageSendService.sendNoticeToUser(auditTemplateId,"访客"+visitorApplyDb.getVisitorName()+"提交了一条预约申请，编号为"+visitorApplyDb.getApplyCode()+"请及时审核！", Arrays.asList(Long.valueOf(visitorApplyDb.getManagerId().split(",")[index])));
            }
            visitorApplyReview.setReviewType("02");
        }else{
            if(visitorApplyDb.getStatus().equals(VisitorStatusEnum.总经理审核.getCode())){
                visitorApplyDb.setStatus(VisitorStatusEnum.已审核.getCode());
                visitorApplyReview.setReviewType("02");
                messageSendService.sendNoticeToApply(resultTemplateId,"尊敬的访客您好，您提交的访客编号为"+visitorApplyDb.getApplyCode()+"已审批通过！", visitorApplyDb.getMobile());
                //本地生成一个二维码推送给访客
                String filePath = RuoYiConfig.getProfile();
                File file = new File(filePath+"/qr/"+visitorApplyDb.getApplyCode().substring(2,6)+File.separator+visitorApplyDb.getApplyCode().substring(6,8)+File.separator+visitorApplyDb.getApplyCode().substring(8,10));
                if(!file.exists()){
                    file.mkdirs();
                }
                QRCodeGenerator.generateQRCode(doorDetailUrl+"?applyId="+cmd.getApplyId(),file+File.separator+visitorApplyDb.getApplyCode()+".png",400,400);
            }else{
                if(visitorApplyDb.getManagerIndex()+1 == visitorApplyDb.getManagerId().split(",").length){
                    visitorApplyDb.setStatus(VisitorStatusEnum.总经理审核.getCode());
                    visitorApplyReview.setReviewType("03");
                    messageSendService.sendNoticeToUser(auditTemplateId,"访客"+visitorApplyDb.getVisitorName()+"提交了一条预约申请，编号为"+visitorApplyDb.getApplyCode()+"请及时审核！", Arrays.asList(Long.valueOf(visitorApplyDb.getLeaderId())));
                }else{
                    int index = visitorApplyDb.getManagerIndex()+1;
                    visitorApplyDb.setManagerIndex(index);
                    visitorApplyReview.setReviewType("02");
                    messageSendService.sendNoticeToUser(auditTemplateId,"访客"+visitorApplyDb.getVisitorName()+"提交了一条预约申请，编号为"+visitorApplyDb.getApplyCode()+"请及时审核！", Arrays.asList(Long.valueOf(visitorApplyDb.getManagerId().split(",")[index])));
                }

            }
        }
        visitorApplyReview.setApplyId(cmd.getApplyId());
        //类型被访人
        visitorApplyReview.setIntervieweeId(userId);
        visitorApplyReview.setIntervieweeStatus(Boolean.TRUE);
        Integer currentVersion = redisHelper.hGet("com.ruoyi.visitor.applyVersion", String.valueOf(cmd.getApplyId()), Integer.class) == null
                ? 1 : redisHelper.hGet("com.ruoyi.visitor.applyVersion", String.valueOf(cmd.getApplyId()), Integer.class);
        visitorApplyReview.setVersion(currentVersion);
        visitorApplyReview.setCreateBy(String.valueOf(userId));
        visitorApplyReview.setCreateTime(new Date());
        visitorApplyReviewMapper.insert(visitorApplyReview);
        //sendQrToVisitor(visitorApplyDb);
        return visitorApplyMapper.updateById(visitorApplyDb);
    }

    @Override
    public Map<String, Object> tjDailyNum() {
        Map<String, Object> map = new HashMap<>();
        Long days = DateUtil.between(DateUtil.beginOfMonth(new Date()), DateUtil.beginOfMonth(DateUtil.nextMonth()), DateUnit.DAY);
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getCreateTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getCreateTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= days; i++) {
            Date startTime = DateUtil.offset(DateUtil.beginOfDay(DateUtil.beginOfMonth(new Date())), DateField.DAY_OF_MONTH, i - 1);
            Date endTime = DateUtil.offset(DateUtil.endOfDay(DateUtil.beginOfMonth(new Date())), DateField.DAY_OF_MONTH, i - 1);
            long num = monthList.stream().filter(f -> f.getCreateTime().after(startTime) && f.getCreateTime().before(endTime)).count();
            dateList.add(DateUtil.format(startTime,"MM-dd"));
            numList.add(num);
        }
        map.put("dateIndex", dateList);
        map.put("actualData", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjWeeklyNum() {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getCreateTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getCreateTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= 7; i++) {
            Date startTime = DateUtil.offsetDay(DateUtil.beginOfDay(new Date()),i - 7);
            Date endTime = DateUtil.offsetDay(DateUtil.endOfDay(new Date()),i - 7);
            long num = monthList.stream().filter(f -> f.getCreateTime().after(startTime) && f.getCreateTime().before(endTime)).count();
            dateList.add(DateUtil.format(DateUtil.offset(new Date(),DateField.DAY_OF_MONTH,i-7),"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjWeeklyNumDone() {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .eq(VisitorApply::getStatus,VisitorStatusEnum.已完结.getCode())
                        .gt(VisitorApply::getCreateTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getCreateTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= 7; i++) {
            Date startTime = DateUtil.offsetDay(DateUtil.beginOfDay(new Date()),i - 7);
            Date endTime = DateUtil.offsetDay(DateUtil.endOfDay(new Date()),i - 7);
            long num = monthList.stream().filter(f -> f.getCreateTime().after(startTime) && f.getCreateTime().before(endTime)).count();
            dateList.add(DateUtil.format(DateUtil.offset(new Date(),DateField.DAY_OF_MONTH,i-7),"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjWeeklyNumUndo() {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .eq(VisitorApply::getStatus,VisitorStatusEnum.自动关闭.getCode())
                        .gt(VisitorApply::getCreateTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getCreateTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= 7; i++) {
            Date startTime = DateUtil.offsetDay(DateUtil.beginOfDay(new Date()),i - 7);
            Date endTime = DateUtil.offsetDay(DateUtil.endOfDay(new Date()),i - 7);
            long num = monthList.stream().filter(f -> f.getCreateTime().after(startTime) && f.getCreateTime().before(endTime)).count();
            dateList.add(DateUtil.format(DateUtil.offset(new Date(),DateField.DAY_OF_MONTH,i-7),"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjNumPeerTodo() {
        Map<String,Object> map = new HashMap<>();
        List<VisitorApply> visitorApplyList = visitorApplyMapper.selectList(new LambdaQueryWrapper<VisitorApply>());
        if(CollectionUtils.isEmpty(visitorApplyList)){
            map.put("applyNum",0);
            map.put("doorNum",0);
            map.put("queryNum",0);
            map.put("visitorNum",0);
            return map;
        }
        VisitorQueryCmd applyCmd = new VisitorQueryCmd();
        applyCmd.setQueryType("01");
        List<VisitorApply> applyList = SpringUtils.getAopProxy(this).selectVisitorApplyList(applyCmd);
        map.put("applyNum",applyList.size());
        VisitorQueryCmd doorCmd = new VisitorQueryCmd();
        doorCmd.setQueryType("02");
        List<VisitorApply> doorList = SpringUtils.getAopProxy(this).selectVisitorApplyList(doorCmd);
        map.put("doorNum",doorList.size());
        map.put("queryNum",visitorApplyList.size());
        List<VisitorApply> resultList = visitorApplyList.stream().filter(f->f.getAppointmentTime().after(DateUtil.beginOfDay(new Date()))&&f.getAppointmentTime().before(DateUtil.endOfDay(new Date()))).collect(Collectors.toList());
        map.put("visitorNum",resultList.stream().mapToInt(VisitorApply::getVisitorNumber).sum());
        return map;
    }

    @Override
    public List<VisitorApplyVo> getVisitorApplyVosNoAuth(List<VisitorApply> list) {
        List<VisitorApplyVo> resultList = visitorApplyConvert.dosToVos(list);
        resultList.forEach(e -> {
            e.setStatusCn(VisitorStatusEnum.getDescByCode(e.getStatus()));
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                e.setIntervieweeName(sysUser.getNickName());
            }
            e.setSexCn(SexEnum.getDescByCode(e.getSex()));
            e.setIntervieweeFlag(Boolean.FALSE);
            e.setManagerFlag(Boolean.FALSE);
            String date = DateUtil.format(e.getCreateTime(),"yyyy/MM/dd");
            e.setQrUrl(prefixUrl+date+File.separator+e.getApplyCode()+".png");
        });
        return resultList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int discard(VisitorApplySubmit cmd) {
        VisitorApply visitorApplyDb = visitorApplyMapper.selectById(cmd.getApplyId());
        if(ObjectUtils.isEmpty(visitorApplyDb)){
            throw new RuntimeException("查询不到预约申请信息");
        }
        visitorApplyDb.setStatus(VisitorStatusEnum.已废弃.getCode());
        return visitorApplyMapper.updateById(visitorApplyDb);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void timeoutHandling() {
        Date lastDay = DateUtil.endOfDay(new Date());
        List<VisitorApply> list = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .eq(VisitorApply::getStatus,VisitorStatusEnum.已放行.getCode())
                        .le(VisitorApply::getCreateTime,lastDay));
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        list.forEach(e->{
            e.setStatus(VisitorStatusEnum.自动关闭.getCode());
        });
        this.saveOrUpdateBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int scanQrForAllowH5(VisitorApplySubmit cmd) {
        Long userId;
        try{
            userId = SecurityUtils.getUserId();
        }catch (Exception e){
            throw new ServiceException("获取不到用户信息，请重新登录");
        }
        VisitorApply visitorApplyDb = visitorApplyMapper.selectById(cmd.getApplyId());
        if (ObjectUtils.isEmpty(visitorApplyDb)) {
            throw new BusinessException("查询不到预约单记录信息");
        }
        VisitorApplyRecord visitorApplyRecord = new VisitorApplyRecord();
        visitorApplyRecord.setApplyId(visitorApplyDb.getApplyId());
        visitorApplyRecord.setDoormanUserId(String.valueOf(userId));
        visitorApplyRecord.setCreateTime(new Date());
        visitorApplyRecord.setUrl(cmd.getUrl());
        if (VisitorStatusEnum.已审核.getCode().equals(visitorApplyDb.getStatus())) {
            // 校验当前时间是否在预约时间之后
            if(visitorApplyDb.getAppointmentTime().after(new Date())||DateUtil.endOfDay(visitorApplyDb.getAppointmentTime()).before(new Date())){
                throw new RuntimeException("当前时间不在预约单批准时间范围内，请在"+DateUtil.format(visitorApplyDb.getAppointmentTime(),"yyyy-MM-dd HH:mm:ss")+"至"+DateUtil.format(DateUtil.endOfDay(visitorApplyDb.getAppointmentTime()),"yyyy-MM-dd HH:mm:ss")+"放行！");
            }
            visitorApplyDb.setStatus(VisitorStatusEnum.已放行.getCode());
            // 0-进 1-出
            visitorApplyRecord.setType("0");
        } else if (VisitorStatusEnum.已放行.getCode().equals(visitorApplyDb.getStatus())) {
            visitorApplyDb.setStatus(VisitorStatusEnum.已完结.getCode());
            visitorApplyRecord.setType("1");
        } else{
            throw new BusinessException("当前申请单状态异常");
        }
        visitorApplyRecordMapper.insert(visitorApplyRecord);
        return visitorApplyMapper.updateById(visitorApplyDb);
    }

    @Override
    public Map<String, Object> tjNumBetweenDate(String startTime,String endTime) {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getCreateTime, startTime)
                        .lt(VisitorApply::getCreateTime, DateUtil.endOfDay(DateUtil.parse(endTime,"yyyy-MM-dd HH:mm:ss"))));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        Long days = DateUtil.betweenDay(DateUtil.parseDate(startTime),DateUtil.parseDate(endTime),false);
        for (int i = 0; i <= days; i++) {
            Date startDate = DateUtil.offsetDay(DateUtil.parse(startTime,"yyyy-MM-dd HH:mm:ss"),i);
            Date endDate = DateUtil.endOfDay(startDate);
            long num = monthList.stream().filter(f -> f.getCreateTime().after(startDate) && f.getCreateTime().before(endDate)).count();
            dateList.add(DateUtil.format(startDate,"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjDailyVisitor() {
        Map<String, Object> map = new HashMap<>();
        Long days = DateUtil.between(DateUtil.beginOfMonth(new Date()), DateUtil.beginOfMonth(DateUtil.nextMonth()), DateUnit.DAY);
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getAppointmentTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getAppointmentTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= days; i++) {
            Date startTime = DateUtil.offset(DateUtil.beginOfDay(DateUtil.beginOfMonth(new Date())), DateField.DAY_OF_MONTH, i - 1);
            Date endTime = DateUtil.offset(DateUtil.endOfDay(DateUtil.beginOfMonth(new Date())), DateField.DAY_OF_MONTH, i - 1);
            long num = monthList.stream().filter(f -> f.getAppointmentTime().after(startTime) && f.getAppointmentTime().before(endTime)).mapToInt(VisitorApply::getVisitorNumber).sum();
            dateList.add(DateUtil.format(startTime,"MM-dd"));
            numList.add(num);
        }
        map.put("dateIndex", dateList);
        map.put("actualData", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjWeeklyVisitor() {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getAppointmentTime, DateUtil.beginOfMonth(new Date()))
                        .lt(VisitorApply::getAppointmentTime, DateUtil.endOfMonth(new Date())));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        for (int i = 1; i <= 7; i++) {
            Date startTime = DateUtil.offsetDay(DateUtil.beginOfDay(new Date()),i - 7);
            Date endTime = DateUtil.offsetDay(DateUtil.endOfDay(new Date()),i - 7);
            long num = monthList.stream().filter(f -> f.getAppointmentTime().after(startTime) && f.getAppointmentTime().before(endTime)).mapToInt(VisitorApply::getVisitorNumber).sum();
            dateList.add(DateUtil.format(DateUtil.offset(new Date(),DateField.DAY_OF_MONTH,i-7),"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

    @Override
    public Map<String, Object> tjVisitorsBetweenDate(String startTime, String endTime) {
        Map<String, Object> map = new HashMap<>();
        List<VisitorApply> monthList = visitorApplyMapper.selectList(
                new LambdaQueryWrapper<VisitorApply>()
                        .gt(VisitorApply::getAppointmentTime, startTime)
                        .lt(VisitorApply::getAppointmentTime, DateUtil.endOfDay(DateUtil.parse(endTime,"yyyy-MM-dd HH:mm:ss"))));
        List<String> dateList = Lists.newArrayList();
        List<Long> numList = Lists.newArrayList();
        Long days = DateUtil.betweenDay(DateUtil.parseDate(startTime),DateUtil.parseDate(endTime),false);
        for (int i = 0; i <= days; i++) {
            Date startDate = DateUtil.offsetDay(DateUtil.parse(startTime,"yyyy-MM-dd HH:mm:ss"),i);
            Date endDate = DateUtil.endOfDay(startDate);
            long num = monthList.stream().filter(f -> f.getAppointmentTime().after(startDate) && f.getAppointmentTime().before(endDate)).mapToInt(VisitorApply::getVisitorNumber).sum();
            dateList.add(DateUtil.format(startDate,"MM-dd"));
            numList.add(num);
        }
        map.put("categories", dateList);
        map.put("dataList", numList);
        return map;
    }

}