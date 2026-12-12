package com.reForm.backend.ai.port;

import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

/**
 * Port for stateless LLM text/tool generation calls (used by Mode 2 and Mode 3).
 */
public interface IGeminiRestService {

    Mono<JsonNode> callGemini(String systemPrompt, String userTranscript, List<Map<String, Object>> tools);
}
