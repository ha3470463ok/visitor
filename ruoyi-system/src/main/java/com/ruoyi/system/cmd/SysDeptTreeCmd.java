package com.ruoyi.system.cmd;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysDeptTreeCmd implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 人员姓名*/
    private String nickName;

}
