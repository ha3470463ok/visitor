package com.ruoyi.web.controller.statistics;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.visitor.service.IVisitorApplyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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






}
