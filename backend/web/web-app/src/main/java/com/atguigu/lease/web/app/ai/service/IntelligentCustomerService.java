package com.atguigu.lease.web.app.ai.service;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean({VectorStore.class, ChatClient.class})
public class IntelligentCustomerService {

    private final VectorStore vectorStore;

    private final ChatClient ragChatClient;

    private final ChatClient toolChatClient;



    @PostConstruct
    public void init() {
        long startTime = System.currentTimeMillis();
        log.info("开始加载知识库文档");
        try {
            ClassPathResource resource = new ClassPathResource("knowledge/rental_guide.md");
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            List<Document> documents = reader.get();
            log.info("文档解析完成，共解析了{}块文档", documents.size());
            
            TokenTextSplitter splitter = new TokenTextSplitter();
            List<Document> chunks = splitter.apply(documents);
            log.info("文档切分完成，共 {} 个片段", chunks.size());
            
            vectorStore.add(chunks);
            long endTime = System.currentTimeMillis();
            log.info("向量数据库加载完成，耗时 {} ms", endTime - startTime);
        } catch (Exception e) {
            log.error("知识库加载失败", e);
        }
    }

    public Flux<String> ragChat(String prompt, String chatId) {

        try {
            return ragChatClient.prompt()
                    .user(prompt)
                    .advisors(a -> a.param("conversationId", chatId))
                    .stream()
                    .content();
        } catch (Exception e) {
            log.error("AI服务调用失败", e);
            return Flux.just("抱歉，服务出现问题，请稍后再试或联系客服。");
        }
    }

    public Flux<String> toolChat(String prompt, String chatId) {

        try {
            return toolChatClient.prompt()
                    .user(prompt)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
                    .stream()
                    .content();
        } catch (Exception e) {
            log.error("AI服务调用失败", e);
            return Flux.just("抱歉，服务出现问题，请稍后再试或联系客服。");
        }
    }
}
