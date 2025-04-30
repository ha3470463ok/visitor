package com.ruoyi.web.controller.visitor;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.visitor.cmd.VisitorApplyReviewQueryCmd;
import com.ruoyi.visitor.domain.VisitorApplyReview;
import com.ruoyi.visitor.service.IVisitorApplyReviewService;
import io.swagger.annotations.Api;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Api("访客预约审核管理")
@RestController
@RequestMapping("/visitor/applyReview")
public class VisitorApplyReviewController extends BaseController {

    @Resource
    private IVisitorApplyReviewService visitorApplyReviewService;

    @GetMapping("/list")
    public TableDataInfo list(@Validated VisitorApplyReviewQueryCmd cmd){
        startPage();
        List<VisitorApplyReview> list = visitorApplyReviewService.selectVisitorApplyReviewList(cmd);
        return getDataTable(list,list);
    }



}
