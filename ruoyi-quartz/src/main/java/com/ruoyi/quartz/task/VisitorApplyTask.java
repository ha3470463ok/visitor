package com.ruoyi.quartz.task;

import com.ruoyi.visitor.service.IVisitorApplyService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 访客申请定时任务
 */
@Component("visitorApplyTask")
public class VisitorApplyTask {

    @Resource
    private IVisitorApplyService visitorApplyService;

    /**
     * 超时处理访客预约单
     */
    public void timeoutHandling(){
        visitorApplyService.timeoutHandling();
    }

}
