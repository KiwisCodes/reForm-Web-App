package com.reForm.backend.ai.service;

import com.reForm.backend.ai.domain.TranscriptTurn;
import com.reForm.backend.ai.event.SessionStateSnapshotEvent;
import com.reForm.backend.ai.websocket.WebSocketSessionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shared helper for mock voice adapters to emit client transcript frames and session snapshots.
 */
@Slf4j
@Component
@Profile("mock")
@RequiredArgsConstructor
class MockVoiceSessionSupport {

    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    void initClientSession(WebSocketSession clientSession, String greeting) {
        WebSocketSession safeClient = WebSocketSessionUtils.wrapSafeSession(clientSession);
        clientSession.getAttributes().put("safeClientSession", safeClient);
        emitTranscript(clientSession, "TRANSCRIPT_AI", "model", greeting);
    }

    void handleTextTurn(WebSocketSession clientSession, String text, String replyPrefix) {
        emitTranscript(clientSession, "TRANSCRIPT_USER", "user", text);
        emitTranscript(clientSession, "TRANSCRIPT_AI", "model", replyPrefix + text);
    }

    void acknowledgeAudioChunk(WebSocketSession clientSession, byte[] audioData, String modeLabel) {
        AtomicInteger chunks = (AtomicInteger) clientSession.getAttributes()
                .computeIfAbsent("mockAudioChunks", k -> new AtomicInteger(0));
        int count = chunks.incrementAndGet();
        if (count == 1 || count % 50 == 0) {
            log.debug("[MOCK {}] Received {} audio chunks (latest {} bytes)", modeLabel, count, audioData.length);
        }
    }

    void emitTranscript(WebSocketSession clientSession, String eventType, String speaker, String text) {
        WebSocketSession activeClient = (WebSocketSession) clientSession.getAttributes().get("safeClientSession");
        if (activeClient != null && activeClient.isOpen()) {
            try {
                activeClient.sendMessage(new TextMessage(objectMapper.writeValueAsString(Map.of(
                        "type", eventType,
                        "text", text
                ))));
            } catch (IOException e) {
                log.warn("[MOCK VOICE] Failed to send {} frame to client", eventType, e);
            }
        }

        AtomicInteger turnCounter = (AtomicInteger) clientSession.getAttributes()
                .computeIfAbsent("turnCounter", k -> new AtomicInteger(1));
        int turnId = turnCounter.getAndIncrement();
        String activeBlockId = (String) clientSession.getAttributes().getOrDefault("activeBlockId", "");
        eventPublisher.publishEvent(new SessionStateSnapshotEvent(
                clientSession.getId(),
                new TranscriptTurn(turnId, speaker, text, Instant.now().toEpochMilli(), activeBlockId)
        ));
    }

    void close(WebSocketSession clientSession) {
        clientSession.getAttributes().remove("safeClientSession");
    }
}
