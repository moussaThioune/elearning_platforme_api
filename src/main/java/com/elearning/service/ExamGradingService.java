package com.elearning.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import com.elearning.entity.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExamGradingService {

    private final AnthropicClient client;

    @Value("${anthropic.model:claude-opus-4-8}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public record GradingResult(List<AnswerScore> scores, String summary) {}
    public record AnswerScore(Long questionId, double score, String comment, String transcribedAnswer) {}

    public GradingResult gradeSubmission(ExamSubmission submission) {
        Exam exam = submission.getExamStudent().getExam();
        String prompt = buildGradingPrompt(exam, submission);

        try {
            MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.of(model))
                .maxTokens(4096L)
                .addUserMessage(prompt)
                .build();

            Message response = client.messages().create(params);
            String rawText = response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(t -> t.text())
                .findFirst()
                .orElse("{}");

            return parseGradingResponse(rawText, submission);
        } catch (Exception e) {
            log.error("Erreur lors de la correction IA pour soumission {}: {}", submission.getId(), e.getMessage());
            return buildFallbackResult(submission);
        }
    }

    private String buildGradingPrompt(Exam exam, ExamSubmission submission) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tu es un correcteur d'examen expert. Corrige les réponses d'un étudiant et retourne un JSON structuré.\n\n");
        sb.append("TITRE DE L'EXAMEN: ").append(exam.getTitle()).append("\n\n");
        sb.append("QUESTIONS ET RÉPONSES DE RÉFÉRENCE:\n");

        for (ExamQuestion q : exam.getQuestions()) {
            sb.append("Q").append(q.getOrderIndex()).append(" [ID:").append(q.getId()).append("] (max: ")
              .append(q.getMaxScore()).append(" pts): ").append(q.getQuestionText()).append("\n");
            sb.append("Réponse de référence: ").append(q.getReferenceAnswer()).append("\n\n");
        }

        sb.append("RÉPONSES DE L'ÉTUDIANT:\n");
        for (ExamAnswer answer : submission.getAnswers()) {
            sb.append("Q").append(answer.getQuestion().getOrderIndex())
              .append(" [ID:").append(answer.getQuestion().getId()).append("]: ")
              .append(answer.getStudentAnswer() != null ? answer.getStudentAnswer() : "(pas de réponse)")
              .append("\n");
        }

        sb.append("""

Réponds UNIQUEMENT avec un JSON valide dans ce format exact (sans markdown):
{
  "scores": [
    {"questionId": <id>, "score": <note obtenue>, "comment": "<commentaire constructif en français>"},
    ...
  ],
  "summary": "<résumé global de la performance de l'étudiant en français, 2-3 phrases>"
}

Règles de correction:
- La note doit être entre 0 et le maximum de la question
- Sois juste mais bienveillant dans les commentaires
- Donne des explications constructives pour aider l'étudiant à progresser
- Si la réponse est correcte, dis-le clairement
""");

        return sb.toString();
    }

    private GradingResult parseGradingResponse(String rawText, ExamSubmission submission) {
        try {
            String jsonText = rawText.trim();
            int start = jsonText.indexOf('{');
            int end = jsonText.lastIndexOf('}');
            if (start >= 0 && end > start) {
                jsonText = jsonText.substring(start, end + 1);
            }

            JsonNode root = objectMapper.readTree(jsonText);
            JsonNode scoresNode = root.get("scores");
            String summary = root.has("summary") ? root.get("summary").asText() : "";

            List<AnswerScore> scores = new java.util.ArrayList<>();
            if (scoresNode != null && scoresNode.isArray()) {
                for (JsonNode s : scoresNode) {
                    scores.add(new AnswerScore(
                        s.get("questionId").asLong(),
                        s.get("score").asDouble(),
                        s.has("comment") ? s.get("comment").asText() : "",
                        null
                    ));
                }
            }
            return new GradingResult(scores, summary);
        } catch (Exception e) {
            log.error("Erreur parsing réponse IA: {}", e.getMessage());
            return buildFallbackResult(submission);
        }
    }

    private GradingResult buildFallbackResult(ExamSubmission submission) {
        List<AnswerScore> scores = submission.getAnswers().stream()
            .map(a -> new AnswerScore(a.getQuestion().getId(), 0.0, "Correction manuelle requise", null))
            .toList();
        return new GradingResult(scores, "La correction automatique a échoué. Une révision manuelle est nécessaire.");
    }
}
