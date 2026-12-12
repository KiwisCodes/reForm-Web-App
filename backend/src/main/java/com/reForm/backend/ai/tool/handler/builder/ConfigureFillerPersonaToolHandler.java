package com.reForm.backend.ai.tool.handler.builder;

import com.reForm.backend.ai.tool.port.IToolCallHandler;
import com.reForm.backend.form.port.IFormAiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.JsonNode;

import java.util.Map;
import java.util.UUID;

/**
 * TOOL HANDLER: configureFillerPersona
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigureFillerPersonaToolHandler implements IToolCallHandler {

    private final IFormAiPort formAiPort;

    @Override
    public String getFunctionName() {
        return "configureFillerPersona";
    }

    @Override
    public Map<String, Object> execute(WebSocketSession clientSession, JsonNode functionCall, String callId) {
        String formId = (String) clientSession.getAttributes().get("formId");
        JsonNode args = functionCall.path("args");

        String tone = args.path("tone").asText("professional");
        String voiceName = args.path("voiceName").asText(null);
        String customInstructions = args.path("customInstructions").asText(null);
        String targetBlockId = args.path("targetBlockId").asText(null);
        Float temperature = args.has("temperature") ? (float) args.path("temperature").asDouble() : null;

        log.info("🎭 [CONFIGURE PERSONA HANDLER] FormId: {}, TargetBlockId: {}, Tone: {}, Voice: {}, Temp: {}",
                formId, targetBlockId, tone, voiceName, temperature);

        if (formId != null && !formId.isBlank()) {
            try {
                formAiPort.configureFillerPersona(
                        UUID.fromString(formId),
                        tone,
                        voiceName,
                        customInstructions,
                        targetBlockId,
                        temperature
                );
                log.info("✅ Delegated FormAiAgentProfile configuration to form port for FormId: {}", formId);
            } catch (Exception e) {
                log.error("Failed to update FormAiAgentProfile for formId: {}", formId, e);
            }
        }

        return Map.of(
                "id", callId,
                "name", getFunctionName(),
                "response", Map.of("result", Map.of(
                        "status", "SUCCESS",
                        "message", "Persona configured for tone: " + tone
                ))
        );
    }
}
