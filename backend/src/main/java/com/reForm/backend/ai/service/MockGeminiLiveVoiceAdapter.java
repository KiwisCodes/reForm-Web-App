package com.reForm.backend.ai.service;

import com.reForm.backend.ai.port.IAiVoiceAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

/**
 * Mock Mode 4 (Gemini Live) voice adapter active under the {@code mock} profile.
 * Simulates real-time bidirectional transcripts without opening an external Gemini WebSocket.
 */
@Slf4j
@Component("geminiLiveVoiceAdapter")
@Profile("mock")
@RequiredArgsConstructor
public class MockGeminiLiveVoiceAdapter implements IAiVoiceAdapter {

    private final MockVoiceSessionSupport mockSupport;

    @Override
    public void startSession(String userId, WebSocketSession clientSession) {
        log.info("[MOCK MODE 4] Started simulated Gemini Live session for user: {}", userId);
        mockSupport.initClientSession(clientSession, "[Mock Gemini Live] Connected! Ready for your input.");
    }

    @Override
    public void sendClientAudio(WebSocketSession clientSession, byte[] audioData) {
        mockSupport.acknowledgeAudioChunk(clientSession, audioData, "MODE 4");
    }

    @Override
    public void sendClientText(WebSocketSession clientSession, String text) {
        mockSupport.handleTextTurn(clientSession, text, "[Mock Gemini Live] Echo: ");
    }

    @Override
    public void closeSession(WebSocketSession clientSession) {
        log.info("[MOCK MODE 4] Closed simulated Gemini Live session: {}", clientSession.getId());
        mockSupport.close(clientSession);
    }
}
