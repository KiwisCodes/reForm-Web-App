package com.reForm.backend.ai.service;

import com.reForm.backend.ai.port.IGeminiRestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * Mock LLM REST implementation active under the {@code mock} Spring profile.
 * Returns deterministic Gemini-shaped JSON payloads without requiring external API keys.
 */
@Slf4j
@Service
@Profile("mock")
@RequiredArgsConstructor
public class MockGeminiFlashRestService implements IGeminiRestService {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<JsonNode> callGemini(String systemPrompt, String userTranscript, List<Map<String, Object>> tools) {
        log.info("[MOCK GEMINI REST] Simulating response for transcript: '{}'", userTranscript);
        String reply = "[Mock AI] Received: \"" + (userTranscript == null ? "" : userTranscript) + "\". How would you like to proceed?";
        Map<String, Object> payload = Map.of(
                "candidates", List.of(
                        Map.of("content", Map.of("parts", List.of(Map.of("text", reply))))
                )
        );
        return Mono.just(objectMapper.valueToTree(payload));
    }
}
