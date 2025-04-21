package com.ruoyi.visitor.convert;


import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.domain.VisitorApply;
import com.ruoyi.visitor.vo.VisitorApplyVo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VisitorApplyConvert {

    VisitorApply cmdToDo(VisitorApplyAddCmd cmd);

    List<VisitorApplyVo> dosToVos(List<VisitorApply> list);

    VisitorApplyVo doToVo(VisitorApply visitorApply);
}
