package com.ruoyi.visitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.visitor.cmd.VisitorQueryCmd;
import com.ruoyi.visitor.domain.VisitorApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 访客申请Mapper接口
 * 
 * @author shj
 * @date 2025-04-16
 */
public interface VisitorApplyMapper extends BaseMapper<VisitorApply>
{

    List<VisitorApply> selectApplyListByMine(@Param("adminFlag") Boolean adminFlag,@Param("userId") Long userId,@Param("cmd") VisitorQueryCmd cmd);

}
