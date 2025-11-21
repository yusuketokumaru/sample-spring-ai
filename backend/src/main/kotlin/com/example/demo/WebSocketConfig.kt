package com.example.demo

import com.example.demo.usecase.RAGQueryUseCase
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.springframework.web.socket.handler.TextWebSocketHandler

@Configuration
@EnableWebSocket
class WebSocketConfig(private val ragWebSocketHandler: RAGWebSocketHandler) : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(ragWebSocketHandler, "/ws/query").setAllowedOrigins("*")
    }
}

@Component
class RAGWebSocketHandler(
    private val ragQueryUseCase: RAGQueryUseCase
) : TextWebSocketHandler() {

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        // クライアントから受信した JSON メッセージ
        val json = jacksonObjectMapper().readTree(message.payload)
        val question = json["q"].asText()
        val namespace = json["namespace"]?.asText()

        // RAGQueryUseCase で回答
        val answer = ragQueryUseCase.answer(question, namespace)

        // クライアントに送信
        session.sendMessage(TextMessage(answer ?: "No answer"))
    }
}