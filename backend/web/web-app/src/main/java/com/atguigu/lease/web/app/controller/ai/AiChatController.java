package com.atguigu.lease.web.app.controller.ai;


import com.atguigu.lease.web.app.ai.service.IntelligentCustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
@ConditionalOnBean(IntelligentCustomerService.class)
public class AiChatController {

    private final IntelligentCustomerService intelligentCustomerService;

    @GetMapping(value = "/ragChat", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=utf-8")
    public Flux<String> ragChat(String prompt, String chatId){
        return intelligentCustomerService.ragChat(prompt,chatId);
    }

    @GetMapping(value = "/toolChat", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=utf-8")
    public Flux<String> toolChat(String prompt, String chatId){
        return intelligentCustomerService.toolChat(prompt,chatId);
    }
}
