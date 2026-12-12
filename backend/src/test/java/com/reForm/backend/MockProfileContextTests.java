package com.reForm.backend;

import com.reForm.backend.ai.domain.VoiceMode;
import com.reForm.backend.ai.factory.AiVoiceAdapterFactory;
import com.reForm.backend.ai.port.IGeminiRestService;
import com.reForm.backend.ai.service.MockCascadedVoiceAdapter;
import com.reForm.backend.ai.service.MockGeminiFlashRestService;
import com.reForm.backend.ai.service.MockGeminiLiveVoiceAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("mock")
class MockProfileContextTests {

    @Autowired
    private AiVoiceAdapterFactory voiceAdapterFactory;

    @Autowired
    private IGeminiRestService geminiRestService;

    @Test
    void mockProfileWiresMockAdaptersWithoutApiKeys() {
        assertThat(geminiRestService).isInstanceOf(MockGeminiFlashRestService.class);
        assertThat(voiceAdapterFactory.getAdapter(VoiceMode.MODE_4)).isInstanceOf(MockGeminiLiveVoiceAdapter.class);
        assertThat(voiceAdapterFactory.getAdapter(VoiceMode.MODE_3)).isInstanceOf(MockCascadedVoiceAdapter.class);
    }
}
