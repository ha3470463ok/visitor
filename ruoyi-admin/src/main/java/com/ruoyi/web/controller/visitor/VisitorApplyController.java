package com.ruoyi.web.controller.visitor;

import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.enums.SexEnum;
import com.ruoyi.common.enums.VisitorStatusEnum;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.cmd.VisitorApplyAudit;
import com.ruoyi.visitor.cmd.VisitorApplySubmit;
import com.ruoyi.visitor.cmd.VisitorQueryCmd;
import com.ruoyi.visitor.convert.VisitorApplyConvert;
import com.ruoyi.visitor.vo.VisitorApplyVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.service.IVisitorApplyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 访客申请Controller
 * 
 * @author shj
 * @date 2025-04-16
 */
@Api("访客预约管理")
@RestController
@RequestMapping("/visitor/apply")
public class VisitorApplyController extends BaseController
{
    @Autowired
    private IVisitorApplyService visitorApplyService;

    @Autowired
    private VisitorApplyConvert visitorApplyConvert;

    @Resource
    private SysUserMapper sysUserMapper;

    /**
     * 查询访客申请列表
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:list')")
    @GetMapping("/list")
    public TableDataInfo list(VisitorQueryCmd cmd)
    {
        startPage();
        List<VisitorApply> list = visitorApplyService.selectVisitorApplyList(cmd);
        List<VisitorApplyVo> resultList = visitorApplyConvert.dosToVos(list);
        resultList.forEach(e -> {
            e.setStatusCn(VisitorStatusEnum.getDescByCode(e.getStatus()));
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                e.setIntervieweeName(sysUser.getNickName());
            }
            e.setSexCn(SexEnum.getDescByCode(e.getSex()));
        });
        return getDataTable(list,resultList);
    }

    /**
     * 免鉴权查询访客申请列表
     * @param cmd
     * @return
     */
    @Anonymous
    @GetMapping("/listNoAuth")
    public TableDataInfo applyList(VisitorQueryCmd cmd)
    {
        startPage();
        List<VisitorApply> list = visitorApplyService.selectVisitorApplyList(cmd);
        List<VisitorApplyVo> resultList = visitorApplyConvert.dosToVos(list);
        resultList.forEach(e -> {
            e.setStatusCn(VisitorStatusEnum.getDescByCode(e.getStatus()));
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                e.setIntervieweeName(sysUser.getNickName());
            }
            e.setSexCn(SexEnum.getDescByCode(e.getSex()));
        });
        return getDataTable(list,resultList);
    }

    /**
     * 导出访客申请列表
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:export')")
    @Log(title = "访客申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, VisitorQueryCmd cmd)
    {
        List<VisitorApply> list = visitorApplyService.selectVisitorApplyList(cmd);
        List<VisitorApplyVo> resultList = visitorApplyConvert.dosToVos(list);
        resultList.forEach(e -> {
            e.setStatusCn(VisitorStatusEnum.getDescByCode(e.getStatus()));
            SysUser sysUser = sysUserMapper.selectUserById(e.getIntervieweeId());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                e.setIntervieweeName(sysUser.getNickName());
            }
            e.setSexCn(SexEnum.getDescByCode(e.getSex()));
        });
        ExcelUtil<VisitorApplyVo> util = new ExcelUtil<VisitorApplyVo>(VisitorApplyVo.class);
        util.exportExcel(response, resultList, "访客申请数据");
    }

    /**
     * 获取访客申请详细信息
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:query')")
    @GetMapping(value = "/{applyId}")
    public AjaxResult getInfo(@PathVariable("applyId") Long applyId)
    {
        return success(visitorApplyService.selectVisitorApplyByApplyId(applyId));
    }

    /**
     * 新增访客申请
     */
    //@PreAuthorize("@ss.hasPermi('visitor:apply:add')")
    @ApiOperation("临时访客申请")
    //@Log(title = "访客申请", businessType = BusinessType.INSERT)
    @PostMapping
    @Anonymous
    public AjaxResult add(@Validated @RequestBody VisitorApplyAddCmd cmd)
    {
        return toAjax(visitorApplyService.insertVisitorApply(cmd));
    }

    /**
     * 修改访客申请
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:edit')")
    @Log(title = "访客申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody VisitorApply visitorApply)
    {
        return toAjax(visitorApplyService.updateVisitorApply(visitorApply));
    }

    /**
     * 删除访客申请
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:remove')")
    @Log(title = "访客申请", businessType = BusinessType.DELETE)
	@DeleteMapping("/{applyIds}")
    public AjaxResult remove(@PathVariable Long[] applyIds)
    {
        return toAjax(visitorApplyService.deleteVisitorApplyByApplyIds(applyIds));
    }

    /**
     * 被访人审批
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:audit')")
    @Log(title = "访客预约审批",businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public AjaxResult audit(@RequestBody @Validated VisitorApplyAudit cmd){
        return toAjax(visitorApplyService.audit(cmd));
    }

    /**
     * 主管批准
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:submit')")
    @Log(title = "访客预约主管批准")
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody @Validated VisitorApplySubmit cmd){
        return toAjax(visitorApplyService.submit(cmd));
    }

    /**
     * 门岗扫二维码放行访客
     */
    @Log(title = "扫描二维码允许同行或完结")
    @GetMapping("/scanQrForAllow/{applyCode}")
    public AjaxResult scanQrForAllow(@PathVariable("applyCode") String applyCode){
        return toAjax(visitorApplyService.scanQrForAllow(applyCode));
    }

}
