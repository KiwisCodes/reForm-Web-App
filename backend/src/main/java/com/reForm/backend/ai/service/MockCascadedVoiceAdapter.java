package com.reForm.backend.ai.service;

import com.reForm.backend.ai.port.IAiVoiceAdapter;
import com.reForm.backend.ai.port.IGeminiRestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.JsonNode;

import java.util.Collections;

/**
 * Mock Mode 3 (Deepgram STT -> Gemini REST -> Cartesia TTS) voice adapter active under {@code mock}.
 * Runs without Deepgram, Cartesia, or Gemini API keys.
 */
@Slf4j
@Component("cascadedVoiceAdapter")
@Profile("mock")
@RequiredArgsConstructor
public class MockCascadedVoiceAdapter implements IAiVoiceAdapter {

    private final MockVoiceSessionSupport mockSupport;
    private final IGeminiRestService geminiRestService;

    @Override
    public void startSession(String userId, WebSocketSession clientSession) {
        log.info("[MOCK MODE 3] Started simulated Cascaded Voice session for user: {}", userId);
        mockSupport.initClientSession(clientSession, "[Mock Cascaded] Connected! Ready for your input.");
    }

    @Override
    public void sendClientAudio(WebSocketSession clientSession, byte[] audioData) {
        mockSupport.acknowledgeAudioChunk(clientSession, audioData, "MODE 3");
    }

    @Override
    public void sendClientText(WebSocketSession clientSession, String text) {
        mockSupport.emitTranscript(clientSession, "TRANSCRIPT_USER", "user", text);
        geminiRestService.callGemini("", text, Collections.emptyList())
                .subscribe(json -> {
                    JsonNode parts = json.path("candidates").path(0).path("content").path("parts");
                    String aiText = parts.isArray() && !parts.isEmpty()
                            ? parts.get(0).path("text").asText("[Mock Cascaded] Done.")
                            : "[Mock Cascaded] Done.";
                    mockSupport.emitTranscript(clientSession, "TRANSCRIPT_AI", "model", aiText);
                });
    }

    @Override
    public void closeSession(WebSocketSession clientSession) {
        log.info("[MOCK MODE 3] Closed simulated Cascaded Voice session: {}", clientSession.getId());
        mockSupport.close(clientSession);
    }
}
