package com.reForm.backend.ai.service;

import com.reForm.backend.ai.domain.VoiceMode;
import com.reForm.backend.ai.event.SessionStateSnapshotEvent;
import com.reForm.backend.ai.factory.AiVoiceAdapterFactory;
import com.reForm.backend.ai.port.IAiVoiceAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MockAiAdaptersTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("MockGeminiFlashRestService returns Gemini-shaped candidate payload without API key")
    void mockRestReturnsCandidateJson() {
        MockGeminiFlashRestService service = new MockGeminiFlashRestService(objectMapper);

        JsonNode result = service.callGemini("sys", "hello world", List.of()).block();

        assertThat(result).isNotNull();
        String reply = result.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        assertThat(reply).contains("hello world");
    }

    @Test
    @DisplayName("MockGeminiLiveVoiceAdapter and MockCascadedVoiceAdapter work via AiVoiceAdapterFactory without external sockets")
    void mockVoiceAdaptersEmitTranscriptsAndSnapshots() throws Exception {
        ApplicationEventPublisher publisher = Mockito.mock(ApplicationEventPublisher.class);
        MockVoiceSessionSupport support = new MockVoiceSessionSupport(objectMapper, publisher);
        MockGeminiFlashRestService restService = new MockGeminiFlashRestService(objectMapper);

        MockGeminiLiveVoiceAdapter liveAdapter = new MockGeminiLiveVoiceAdapter(support);
        MockCascadedVoiceAdapter cascadedAdapter = new MockCascadedVoiceAdapter(support, restService);

        AiVoiceAdapterFactory factory = new AiVoiceAdapterFactory(Map.of(
                "geminiLiveVoiceAdapter", liveAdapter,
                "cascadedVoiceAdapter", cascadedAdapter
        ));

        IAiVoiceAdapter mode4 = factory.getAdapter(VoiceMode.MODE_4);
        WebSocketSession session4 = mockSession("s4");
        mode4.startSession("user-1", session4);
        mode4.sendClientText(session4, "Add an email field");
        mode4.closeSession(session4);

        IAiVoiceAdapter mode3 = factory.getAdapter(VoiceMode.MODE_3);
        WebSocketSession session3 = mockSession("s3");
        mode3.startSession("user-2", session3);
        mode3.sendClientText(session3, "Tell me about Java");
        mode3.closeSession(session3);

        verify(session4, atLeast(3)).sendMessage(any(TextMessage.class));
        verify(session3, atLeast(3)).sendMessage(any(TextMessage.class));

        ArgumentCaptor<SessionStateSnapshotEvent> captor = ArgumentCaptor.forClass(SessionStateSnapshotEvent.class);
        verify(publisher, times(6)).publishEvent(captor.capture());
        assertThat(captor.getAllValues()).hasSize(6);
    }

    private WebSocketSession mockSession(String id) {
        WebSocketSession session = Mockito.mock(WebSocketSession.class);
        when(session.getId()).thenReturn(id);
        when(session.isOpen()).thenReturn(true);
        when(session.getAttributes()).thenReturn(new ConcurrentHashMap<>());
        return session;
    }
}
