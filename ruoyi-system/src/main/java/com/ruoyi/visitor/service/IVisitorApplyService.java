package com.ruoyi.visitor.service;

import java.util.List;

import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.domain.VisitorApply;

/**
 * 访客申请Service接口
 * 
 * @author shj
 * @date 2025-04-16
 */
public interface IVisitorApplyService 
{
    /**
     * 查询访客申请
     * 
     * @param applyId 访客申请主键
     * @return 访客申请
     */
    public VisitorApply selectVisitorApplyByApplyId(Long applyId);

    /**
     * 查询访客申请列表
     * 
     * @param visitorApply 访客申请
     * @return 访客申请集合
     */
    public List<VisitorApply> selectVisitorApplyList(VisitorApply visitorApply);

    /**
     * 新增访客申请
     * 
     * @param cmd 访客申请
     * @return 结果
     */
    public int insertVisitorApply(VisitorApplyAddCmd cmd);

    /**
     * 修改访客申请
     * 
     * @param visitorApply 访客申请
     * @return 结果
     */
    public int updateVisitorApply(VisitorApply visitorApply);

    /**
     * 批量删除访客申请
     * 
     * @param applyIds 需要删除的访客申请主键集合
     * @return 结果
     */
    public int deleteVisitorApplyByApplyIds(Long[] applyIds);

    /**
     * 删除访客申请信息
     * 
     * @param applyId 访客申请主键
     * @return 结果
     */
    public int deleteVisitorApplyByApplyId(Long applyId);
}
