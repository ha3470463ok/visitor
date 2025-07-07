package com.ruoyi.visitor.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.cmd.VisitorApplyAudit;
import com.ruoyi.visitor.cmd.VisitorApplySubmit;
import com.ruoyi.visitor.cmd.VisitorQueryCmd;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.vo.VisitorApplyVo;

/**
 * 访客申请Service接口
 * 
 * @author shj
 * @date 2025-04-16
 */
public interface IVisitorApplyService extends IService<VisitorApply>
{
    /**
     * 查询访客申请
     * 
     * @param applyId 访客申请主键
     * @return 访客申请
     */
    public VisitorApplyVo selectVisitorApplyByApplyId(Long applyId);

    /**
     * 查询访客申请列表
     * 
     * @param cmd 访客申请
     * @return 访客申请集合
     */
    public List<VisitorApply> selectVisitorApplyList(VisitorQueryCmd cmd);


    /**
     * 格式转换
     * @param list
     * @return
     */
    List<VisitorApplyVo> getVisitorApplyVos(List<VisitorApply> list);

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

    /**
     * 受访人。主管审核
     * @param cmd
     * @return
     */
    int audit(VisitorApplyAudit cmd);

    /**
     * 门岗扫二维码允许同行
     * @param visitorApplySubmit
     * @return
     */
    int scanQrForAllow(VisitorApplySubmit visitorApplySubmit);

    /**
     * 主管批准
     * @param cmd
     * @return
     */
    int submit(VisitorApplySubmit cmd) throws IOException;

    /**
     * 统计本月预约的每天数量
     * @return
     */
    Map<String, Object> tjDailyNum();

    /**
     * 统计近一周的预约每天数量
     * @return
     */
    Map<String, Object> tjWeeklyNum();

    /**
     * 统计近一周的预约每天完成数量
     * @return
     */
    Map<String, Object> tjWeeklyNumDone();

    /**
     * 统计近一周未完结的预约单
     * @return
     */
    Map<String, Object> tjWeeklyNumUndo();

    /**
     * 统计每个节点数量
     * @return
     */
    Map<String, Object> tjNumPeerTodo();

    /**
     * 获取访客列表
     * @param list
     * @return
     */
    List<VisitorApplyVo> getVisitorApplyVosNoAuth(List<VisitorApply> list);

    /**
     * 作废申请
     * @param cmd
     * @return
     */
    int discard(VisitorApplySubmit cmd);

    /**
     * 超时处理访客预约单
     */
    void timeoutHandling();

    /**
     * 手机端扫描上传进出场照片
     * @param cmd
     * @return
     */
    int scanQrForAllowH5(VisitorApplySubmit cmd);

    /**
     * 统计指定时间内的数量
     * @return
     */
    Map<String, Object> tjNumBetweenDate(String startTime,String endTime);

    /**
     * 统计日常访客数量
     * @return
     */
    Map<String, Object> tjDailyVisitor();

    /**
     * 统计近一周访客数量
     * @return
     */
    Map<String, Object> tjWeeklyVisitor();

    /**
     * 统计自定义日期的访客数量
     * @param startTime
     * @param endTime
     * @return
     */
    Map<String, Object> tjVisitorsBetweenDate(String startTime, String endTime);
}
