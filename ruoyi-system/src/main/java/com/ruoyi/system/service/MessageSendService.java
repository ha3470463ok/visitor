package com.ruoyi.system.service;

import java.util.List;

public interface MessageSendService {

    void sendNoticeToUser(String templateId,String content, List<Long> userIds) ;

}
