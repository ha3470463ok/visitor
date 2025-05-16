package com.ruoyi.visitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.visitor.domain.VisitorApplyRecord;
import com.ruoyi.visitor.mapper.VisitorApplyRecordMapper;
import com.ruoyi.visitor.service.IVisitorApplyRecordService;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class VisitorApplyRecordServiceImpl implements IVisitorApplyRecordService {

    @Resource
    private VisitorApplyRecordMapper visitorApplyRecordMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Value("${qr.prefixUrl}")
    private String prefixUrl;

    @Override
    public List<VisitorApplyRecord> list(VisitorApplyRecord visitorApplyRecord) {
        LambdaQueryWrapper<VisitorApplyRecord> qw = Wrappers.lambdaQuery();
        if(ObjectUtils.isNotEmpty(visitorApplyRecord.getApplyId())){
            qw.eq(VisitorApplyRecord::getApplyId,visitorApplyRecord.getApplyId());
        }
        List<VisitorApplyRecord> resultList = visitorApplyRecordMapper.selectList(qw);
        if(CollectionUtils.isEmpty(resultList)){
            return Lists.newArrayList();
        }
        resultList.forEach(e->{
            if(StringUtil.isNotEmpty(e.getUrl())){
                e.setUrl(prefixUrl+e.getUrl());
            }
            if("0".equals(e.getType())){
                e.setTypeCn("进");
            }else{
                e.setTypeCn("出");
            }
            if(StringUtil.isNotEmpty(e.getDoormanUserId())){
                SysUser sysUser = sysUserMapper.selectUserById(Long.valueOf(e.getDoormanUserId()));
                if(ObjectUtils.isNotEmpty(sysUser)){
                    e.setDoormanUserName(sysUser.getNickName());
                }
            }
        });
        return resultList;
    }
}
