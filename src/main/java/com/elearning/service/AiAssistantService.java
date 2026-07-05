package com.elearning.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.Model;
import com.elearning.dto.request.AiChatRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiAssistantService {

    private final AnthropicClient client;

    @Value("${anthropic.assistant-model:claude-sonnet-4-6}")
    private String model;

    private static final String SYSTEM_PROMPT = """
        Tu es un assistant IA expert en programmation pour une plateforme e-learning.
        Tu aides les étudiants à comprendre les concepts de: Java, Python, JavaScript, Angular, Spring Boot, SQL, et Algorithmes.
        Réponds toujours en français, de manière pédagogique et concise.
        Pour le code, utilise des blocs de code avec ```.
        Encourage et motive les étudiants dans leur apprentissage.
        """;

    private static final int MAX_HISTORY = 10;

    public String chat(AiChatRequest request) {
        List<AiChatRequest.AiChatMessage> history = request.getMessages();
        int from = Math.max(0, history.size() - MAX_HISTORY);

        MessageCreateParams.Builder paramsBuilder = MessageCreateParams.builder()
            .model(Model.of(model))
            .maxTokens(1024L)
            .system(SYSTEM_PROMPT);

        for (AiChatRequest.AiChatMessage msg : history.subList(from, history.size())) {
            if (msg.getContent() == null || msg.getContent().isBlank()) {
                continue;
            }
            MessageParam.Role role = "user".equalsIgnoreCase(msg.getRole())
                ? MessageParam.Role.USER
                : MessageParam.Role.ASSISTANT;
            paramsBuilder.addMessage(MessageParam.builder()
                .role(role)
                .content(msg.getContent())
                .build());
        }

        try {
            Message response = client.messages().create(paramsBuilder.build());
            return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(t -> t.text())
                .findFirst()
                .orElse("Désolé, je n'ai pas pu générer de réponse.");
        } catch (Exception e) {
            log.error("Erreur lors de l'appel à l'assistant IA: {}", e.getMessage());
            throw new IllegalStateException("L'assistant IA est momentanément indisponible. Veuillez réessayer.");
        }
    }
}
