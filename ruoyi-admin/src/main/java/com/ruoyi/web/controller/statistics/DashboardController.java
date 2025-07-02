package com.ruoyi.web.controller.statistics;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.visitor.service.IVisitorApplyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController extends BaseController {

    @Resource
    private IVisitorApplyService visitorApplyService;

    @Log(title = "统计本月预约的每天数量")
    @GetMapping("/tjDailyNum")
    public AjaxResult tjDailyNum(){
        Map<String,Object> map = visitorApplyService.tjDailyNum();
        return AjaxResult.success(map);
    }

    @Log(title = "统计本月预约单的人数")
    @GetMapping("/tjDailyVisitor")
    public AjaxResult tjDailyVisitor(){
        Map<String,Object> map = visitorApplyService.tjDailyVisitor();
        return AjaxResult.success(map);
    }

    @Log(title = "统计指定日期的每天数量")
    @GetMapping("/tjNumBetweenDate")
    public AjaxResult tjNumBetweenDate(@RequestParam("startTime") String startTime,@RequestParam("endTime") String endTime){
        Map<String,Object> map = visitorApplyService.tjNumBetweenDate(startTime,endTime);
        return AjaxResult.success(map);
    }

    @Log(title = "统计指定日期的访客数量")
    @GetMapping("/tjVisitorsBetweenDate")
    public AjaxResult tjVisitorsBetweenDate(@RequestParam("startTime") String startTime,@RequestParam("endTime") String endTime){
        Map<String,Object> map = visitorApplyService.tjVisitorsBetweenDate(startTime,endTime);
        return AjaxResult.success(map);
    }

    @Log(title = "统计近一周预约的每天数量")
    @GetMapping("/tjWeeklyNum")
    public AjaxResult tjWeeklyNum(){
        Map<String,Object> map = visitorApplyService.tjWeeklyNum();
        return AjaxResult.success(map);
    }

    @Log(title = "统计近一周预约单的人数")
    @GetMapping("/tjWeeklyVisitor")
    public AjaxResult tjWeeklyVisitor(){
        Map<String,Object> map = visitorApplyService.tjWeeklyVisitor();
        return AjaxResult.success(map);
    }

    @Log(title = "统计近一周预约的每天完结数量")
    @GetMapping("/tjWeeklyNumDone")
    public AjaxResult tjWeeklyNumDone(){
        Map<String,Object> map = visitorApplyService.tjWeeklyNumDone();
        return AjaxResult.success(map);
    }

    @Log(title = "统计近一周预约的每天未完结数量")
    @GetMapping("/tjWeeklyNumUndo")
    public AjaxResult tjWeeklyNumUndo(){
        Map<String,Object> map = visitorApplyService.tjWeeklyNumUndo();
        return AjaxResult.success(map);
    }

    @Log(title = "统计每个节点数量")
    @GetMapping("/tjNumPeerTodo")
    public AjaxResult tjNumPeerTodo(){
        Map<String,Object> map = visitorApplyService.tjNumPeerTodo();
        return AjaxResult.success(map);
    }




}
