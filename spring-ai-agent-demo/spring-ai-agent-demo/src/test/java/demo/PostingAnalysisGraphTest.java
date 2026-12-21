package demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import demo.Domain.AnalysisReport;
import demo.Domain.CheckpointState;

class PostingAnalysisGraphTest {

    @TempDir
    Path tempDir;

    @Test
    void phase1PausesAtCheckpointAndPhase2ResumesToReport() {
        CheckpointStore store = new CheckpointStore(tempDir.resolve("checkpoint.json"));
        PostingAnalysisGraph graph = new PostingAnalysisGraph(store);

        CheckpointState paused = graph.phase1().result(PostingAnalysisGraph.SAMPLE_INPUT).output();

        assertThat(paused.pausedAtNode()).isEqualTo("checkpoint");
        assertThat(paused.extracted().requiredSkills()).containsExactly("Java", "Spring Boot", "SQL", "Kotlin");
        assertThat(graph.skillTools().invocations).hasValue(1);
        assertThat(store.file()).exists();

        CheckpointState resumed = store.load();
        assertThat(resumed.runId()).isEqualTo(paused.runId());

        AnalysisReport report = graph.phase2().result(resumed).output();

        assertThat(report.fitScore()).isEqualTo(75);
        assertThat(report.daysLeft()).isEqualTo(7);
        assertThat(report.passed()).isTrue();
    }
}
