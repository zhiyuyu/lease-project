package com.atguigu.lease.web.app.ai.config;

import com.atguigu.lease.web.app.ai.function.ApartmentFunction;
import com.atguigu.lease.web.app.ai.function.RoomFunction;
import com.atguigu.lease.web.app.ai.function.UserFunction;
import com.atguigu.lease.web.app.ai.function.ViewAppointmentFunction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiFunctionConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().build();
    }

    @Bean
    public ChatClient ragChatClient(OpenAiChatModel model,
                                 ChatMemory chatMemory,
                                 VectorStore vectorStore
    ) {
        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore).
                searchRequest(SearchRequest.builder()
                        .topK(5)
                        .similarityThreshold(0.3)
                        .build())
                .build();

        return ChatClient.builder(model)
                .defaultSystem(Constant.RAG_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        questionAnswerAdvisor
                )
                .build();
    }

    @Bean
    public ChatClient toolChatClient(OpenAiChatModel model,
                                 ChatMemory chatMemory,
                                 ApartmentFunction apartmentFunction,
                                 RoomFunction roomFunction,
                                 UserFunction userFunction,
                                 ViewAppointmentFunction viewAppointmentFunction
    ) {

        return ChatClient.builder(model)
                .defaultSystem(Constant.TOOL_SYSTEM_PROMPT)
                .defaultTools(apartmentFunction, roomFunction, userFunction, viewAppointmentFunction)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }



    @Bean
    public VectorStore vectorStore(OpenAiEmbeddingModel model) {
        return SimpleVectorStore.builder(model).build();
    }
}
