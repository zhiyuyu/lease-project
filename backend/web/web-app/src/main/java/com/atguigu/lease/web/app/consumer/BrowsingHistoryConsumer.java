package com.atguigu.lease.web.app.consumer;


import com.atguigu.lease.model.dto.BrowsingHistoryMessage;
import com.atguigu.lease.web.app.service.BrowsingHistoryService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BrowsingHistoryConsumer {
    @Autowired
    private BrowsingHistoryService browsingHistoryService;


    //@RabbitListener(queues = "...") 注解告诉 Spring：“请帮我监听这个队列，一旦有消息就调用这个方法”
    @RabbitListener(queues = "browsing.history.queue")
    public void handleBrowsingHistory(BrowsingHistoryMessage message){
        Long userId = message.getUserId();
        Long roomId = message.getRoomId();

        browsingHistoryService.saveHistory(userId, roomId);
    }
}
