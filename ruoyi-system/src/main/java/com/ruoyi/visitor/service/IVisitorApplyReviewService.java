package com.ruoyi.visitor.service;

import com.ruoyi.visitor.cmd.VisitorApplyReviewQueryCmd;
import com.ruoyi.visitor.domain.VisitorApplyReview;

import java.util.List;

public interface IVisitorApplyReviewService {

    /**
     * 查询审核列表
     * @param cmd
     * @return
     */
    List<VisitorApplyReview> selectVisitorApplyReviewList(VisitorApplyReviewQueryCmd cmd);
}
