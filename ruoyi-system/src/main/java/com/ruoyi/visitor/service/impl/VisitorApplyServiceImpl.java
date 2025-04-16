package com.ruoyi.visitor.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.visitor.mapper.VisitorApplyRecordMapper;
import com.ruoyi.visitor.mapper.VisitorApplyReviewMapper;
import org.apache.commons.compress.utils.Lists;
import org.hibernate.validator.constraints.pl.REGON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.visitor.mapper.VisitorApplyMapper;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.service.IVisitorApplyService;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 访客申请Service业务层处理
 * 
 * @author shj
 * @date 2025-04-16
 */
@Service
public class VisitorApplyServiceImpl implements IVisitorApplyService 
{
    @Resource
    private VisitorApplyMapper visitorApplyMapper;

    @Resource
    private VisitorApplyReviewMapper visitorApplyReviewMapper;

    @Resource
    private VisitorApplyRecordMapper visitorApplyRecordMapper;

    /**
     * 查询访客申请
     * 
     * @param applyId 访客申请主键
     * @return 访客申请
     */
    @Override
    public VisitorApply selectVisitorApplyByApplyId(Long applyId)
    {
        return visitorApplyMapper.selectById(applyId);
    }

    /**
     * 查询访客申请列表
     * 
     * @param visitorApply 访客申请
     * @return 访客申请
     */
    @Override
    public List<VisitorApply> selectVisitorApplyList(VisitorApply visitorApply)
    {
        LambdaQueryWrapper<VisitorApply> qw = new LambdaQueryWrapper<>();
        if(StringUtils.isNotEmpty(visitorApply.getStatus())){
            qw.eq(VisitorApply::getStatus,visitorApply.getStatus());
        }
        return visitorApplyMapper.selectList(qw);
    }

    /**
     * 新增访客申请
     * 
     * @param visitorApply 访客申请
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertVisitorApply(VisitorApply visitorApply)
    {
        visitorApply.setCreateTime(DateUtils.getNowDate());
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
    public int updateVisitorApply(VisitorApply visitorApply)
    {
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
    public int deleteVisitorApplyByApplyIds(Long[] applyIds)
    {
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
    public int deleteVisitorApplyByApplyId(Long applyId)
    {
        return visitorApplyMapper.deleteById(applyId);
    }
}
