package com.atguigu.lease.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {

    // ==================== 定义交换机、队列、绑定关系 ====================

    /**
     * 定义一个 Topic 类型的交换机
     */
    @Bean
    public TopicExchange browsingHistoryExchange() {
        return new TopicExchange("browsing.history.exchange");
    }

    /**
     * 定义一个队列
     */
    @Bean
    public Queue browsingHistoryQueue() {
        return new Queue("browsing.history.queue");
    }

    /**
     * 将队列绑定到交换机
     * 路由键为 "save" 的消息会被路由到该队列
     */
    @Bean
    public Binding binding(){
        return BindingBuilder.bind(browsingHistoryQueue())
                .to(browsingHistoryExchange())
                .with("save");
    }
}
