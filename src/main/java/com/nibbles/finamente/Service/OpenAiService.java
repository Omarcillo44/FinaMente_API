package com.nibbles.finamente.Service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class OpenAiService {

    private final ChatClient chatClient;

    public OpenAiService(ChatClient.Builder chatClientBuilder) {
        // Aquí puedes inyectar el prompt de sistema equivalente a lo que hacía tu asistente
        this.chatClient = chatClientBuilder
                .defaultSystem("Eres un asistente para un juego de educación financiera...")
                .build();
    }

    public String obtenerRespuesta(String mensajeUsuario) {
        return this.chatClient.prompt()
                .user(mensajeUsuario)
                .call()
                .content();
    }
}