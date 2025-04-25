package com.ruoyi.web.controller.visitor;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.visitor.domain.VisitorApplyRecord;
import com.ruoyi.visitor.service.IVisitorApplyRecordService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Api("访客预约记录管理")
@RestController
@RequestMapping("/visitor/applyRecord")
public class VisitorApplyRecordController extends BaseController {

    @Resource
    private IVisitorApplyRecordService visitorApplyRecordService;

    @GetMapping("/list")
    public TableDataInfo list(VisitorApplyRecord visitorApplyRecord){
        startPage();
        List<VisitorApplyRecord> list = visitorApplyRecordService.list(visitorApplyRecord);
        return getDataTable(list);

    }

}
