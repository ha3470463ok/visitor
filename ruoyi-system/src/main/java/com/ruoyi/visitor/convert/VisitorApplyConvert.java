package com.ruoyi.visitor.convert;


import com.ruoyi.visitor.cmd.VisitorApplyAddCmd;
import com.ruoyi.visitor.domain.VisitorApply;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VisitorApplyConvert {

    VisitorApply cmdToDo(VisitorApplyAddCmd cmd);

}
