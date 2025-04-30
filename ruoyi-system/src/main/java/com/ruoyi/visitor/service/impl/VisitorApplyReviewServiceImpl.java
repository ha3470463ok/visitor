package com.ruoyi.visitor.service.impl;

import cn.hutool.core.util.BooleanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.visitor.cmd.VisitorApplyReviewQueryCmd;
import com.ruoyi.visitor.domain.VisitorApplyReview;
import com.ruoyi.visitor.mapper.VisitorApplyReviewMapper;
import com.ruoyi.visitor.service.IVisitorApplyReviewService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class VisitorApplyReviewServiceImpl implements IVisitorApplyReviewService {

    @Resource
    private VisitorApplyReviewMapper visitorApplyReviewMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public List<VisitorApplyReview> selectVisitorApplyReviewList(VisitorApplyReviewQueryCmd cmd) {
        LambdaQueryWrapper<VisitorApplyReview> qw = Wrappers.lambdaQuery();
        qw.eq(VisitorApplyReview::getApplyId,cmd.getApplyId());
        qw.orderByDesc(VisitorApplyReview::getCreateTime);
        List<VisitorApplyReview> resultList = visitorApplyReviewMapper.selectList(qw);
        resultList.forEach(e->{
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if(ObjectUtils.isNotEmpty(sysUser)){
                e.setIntervieweeName(sysUser.getNickName());
            }
            if(ObjectUtils.isNotEmpty(e.getIntervieweeStatus())){
                e.setIntervieweeStatusCn(e.getIntervieweeStatus()?"驳回":"同意");
            }
        });
        return resultList;
    }
}
