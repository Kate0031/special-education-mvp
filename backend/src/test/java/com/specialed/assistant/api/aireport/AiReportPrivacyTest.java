package com.specialed.assistant.api.aireport;

import com.specialed.assistant.api.profile.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.specialed.assistant.api.aireport.AiReportModels.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class AiReportPrivacyTest {
    @Test
    void promptUsesRelativeReferencesAndServerRestoresOnlyKnownEvidenceIds() {
        var service = new AiReportService(mock(ProfileService.class), mock(AiReportMapper.class),
                "https://example.invalid", "", "test", 2048);
        var date = LocalDate.of(2026, 7, 17);
        var row = new BehaviorRecordItem(
                987654L, "离开座位", 5, "活动切换", "转身", "任务暂停", "ESCAPE",
                "学校班级样本", "课堂地点样本", date, true
        );

        String prompt = ReflectionTestUtils.invokeMethod(service, "buildPrompt", "本周", "WEEKLY", date,
                List.of(new BehaviorStatItem("TEST", "离开座位", 7)), List.of(row));
        assertThat(prompt).contains("记录1", "周期第1天", "活动切换", "转身", "任务暂停")
                .doesNotContain("987654", "2026-07-17", "学校班级样本", "课堂地点样本");

        String modelBody = """
                {"hypothesizedFunction":{"functionCode":"ESCAPE","reasoning":"根据详录形成的教学假设"},
                 "causalChainAnalysis":[{"recordIds":[1,2,1,987654]}]}
                """;
        String raw = new ObjectMapper().writeValueAsString(Map.of(
                "choices", List.of(Map.of("message", Map.of("content", modelBody)))
        ));
        AiReportResponse report = ReflectionTestUtils.invokeMethod(service, "parseResponse", raw,
                List.of(row), List.of(row));
        assertThat(report).isNotNull();
        assertThat(report.aiGenerated()).isTrue();
        assertThat(report.causalChainAnalysis()).singleElement()
                .satisfies(chain -> assertThat(chain.recordIds()).containsExactly(987654L));
        assertThat(AiReportModels.empty().aiGenerated()).isFalse();
    }
}
