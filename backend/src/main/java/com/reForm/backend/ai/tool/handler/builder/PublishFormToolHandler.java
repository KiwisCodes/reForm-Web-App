package com.reForm.backend.ai.tool.handler.builder;

import com.reForm.backend.ai.tool.port.IToolCallHandler;
import com.reForm.backend.form.port.IFormAiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.JsonNode;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * TOOL HANDLER: publishForm
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PublishFormToolHandler implements IToolCallHandler {

    private final IFormAiPort formAiPort;

    @Override
    public String getFunctionName() {
        return "publishForm";
    }

    @Override
    public Map<String, Object> execute(WebSocketSession clientSession, JsonNode functionCall, String callId) {
        String formId = (String) clientSession.getAttributes().get("formId");
        String visibility = functionCall.path("args").path("visibility").asText("PUBLIC");

        log.info("🚀 [PUBLISH FORM HANDLER] Publishing FormId: {}, Visibility: {}", formId, visibility);

        String publicUrl = "https://reform.app/f/" + formId;

        if (formId != null && !formId.isBlank()) {
            try {
                Optional<String> slugOpt = formAiPort.publishForm(UUID.fromString(formId));
                if (slugOpt.isPresent() && slugOpt.get() != null) {
                    publicUrl = "https://reform.app/f/" + slugOpt.get();
                    log.info("✅ Form status updated to PUBLISHED for FormId: {}", formId);
                }
            } catch (Exception e) {
                log.error("Error publishing form for FormId: {}", formId, e);
            }
        }

        return Map.of(
                "id", callId,
                "name", getFunctionName(),
                "response", Map.of("result", Map.of(
                        "status", "SUCCESS",
                        "formStatus", "PUBLISHED",
                        "publicUrl", publicUrl
                ))
        );
    }
}
