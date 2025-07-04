package com.ruoyi.web.controller.visitor;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.BusinessException;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.cmd.VisitorApplyAudit;
import com.ruoyi.visitor.cmd.VisitorApplySubmit;
import com.ruoyi.visitor.cmd.VisitorQueryCmd;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.service.IVisitorApplyService;
import com.ruoyi.visitor.vo.VisitorApplyVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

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

    /**
     * 查询访客申请列表
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:list')")
    @GetMapping("/list")
    public TableDataInfo list(VisitorQueryCmd cmd)
    {
        startPage();
        List<VisitorApply> list = visitorApplyService.selectVisitorApplyList(cmd);
        List<VisitorApplyVo> resultList = visitorApplyService.getVisitorApplyVos(list);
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
        List<VisitorApply> list;
        if(StringUtils.isEmpty(cmd.getSearchVal())){
            list = Lists.newArrayList();
        }else{
            list = visitorApplyService.selectVisitorApplyList(cmd);
        }
        List<VisitorApplyVo> resultList = visitorApplyService.getVisitorApplyVosNoAuth(list);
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
        List<VisitorApplyVo> resultList = visitorApplyService.getVisitorApplyVos(list);
        ExcelUtil<VisitorApplyVo> util = new ExcelUtil<VisitorApplyVo>(VisitorApplyVo.class);
        util.exportExcel(response, resultList, "访客申请列表");
    }

    /**
     * 匿名获取访客申请详细信息
     */
    @Anonymous
    @GetMapping(value = "/{applyId}")
    public AjaxResult getInfo(@PathVariable("applyId") Long applyId)
    {
        return success(visitorApplyService.selectVisitorApplyByApplyId(applyId));
    }

    /**
     * 获取访客申请详细信息
     */
    @GetMapping(value = "/getApply/{applyId}")
    public AjaxResult getApply(@PathVariable("applyId") Long applyId)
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
    public AjaxResult add(@RequestBody @Validated  VisitorApplyAddCmd cmd)
    {
        try{
            return toAjax(visitorApplyService.insertVisitorApply(cmd));
        }catch (Exception e){
            return AjaxResult.error(e.getMessage()+"，请重新发起申请");
        }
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
     * 主管/总经理批准
     */
    @PreAuthorize("@ss.hasPermi('visitor:apply:submit')")
    @Log(title = "访客预约主管批准")
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody VisitorApplySubmit cmd){
        try{
            return toAjax(visitorApplyService.submit(cmd));
        }catch (Exception e){
            return AjaxResult.error("文件上传异常"+e.getMessage());
        }
    }

    /**
     * 门岗扫二维码放行访客
     */
    @Log(title = "扫描二维码允许同行或完结")
    @GetMapping("/scanQrForAllow/{applyId}")
    public AjaxResult scanQrForAllow(@PathVariable("applyId") Long applyId){
        try{
            return toAjax(visitorApplyService.scanQrForAllow(applyId));
        }catch (Exception e){
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * （手机端）门岗扫二维码放行访客
     */
    @Log(title = "扫描二维码允许同行或完结")
    @PostMapping("/scanQrForAllowH5")
    public AjaxResult scanQrForAllowH5(@RequestBody @Validated VisitorApplySubmit cmd){
        try{
            return toAjax(visitorApplyService.scanQrForAllowH5(cmd));
        }catch (ServiceException e){
            return AjaxResult.error(e.getMessage());
        }catch (BusinessException e){
            return AjaxResult.error(501,e.getMessage());
        }
    }

    /**
     * 作废申请
     * @param cmd
     * @return
     */
    @Log(title = "作废申请")
    @PostMapping("/discard")
    public AjaxResult discard(@RequestBody @Validated VisitorApplySubmit cmd){
        return toAjax(visitorApplyService.discard(cmd));
    }



}
