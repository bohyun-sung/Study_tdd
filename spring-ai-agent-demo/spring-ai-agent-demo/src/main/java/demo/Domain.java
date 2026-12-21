package demo;

import java.time.LocalDate;
import java.util.List;

/**
 * Typed inputs/outputs for every graph node.
 * Each node declares one of these records as its input and output type,
 * so a mismatch between two steps is a compile error, not a runtime surprise.
 */
public final class Domain {

    private Domain() {
    }

    /** Sample input only. No real personal or non-public hiring data is used. */
    public record PostingInput(String title, String body, LocalDate deadline) {
    }

    /** What the model step extracted from the posting text. */
    public record ExtractedPosting(List<String> requiredSkills, List<String> preferredSkills, String experience) {
    }

    /** State persisted at the checkpoint so the flow can pause and resume later. */
    public record CheckpointState(String runId, PostingInput input, ExtractedPosting extracted, String pausedAtNode) {
    }

    /** Deterministic tool output: numbers are computed by code, not by the model. */
    public record ToolResult(List<String> matchedSkills, int fitScore, long daysLeft) {
    }

    /** Deterministic validation (guardrail) output. */
    public record ValidationResult(boolean passed, List<String> reasons, ToolResult toolResult) {
    }

    /** Final report assembled from the validated result. */
    public record AnalysisReport(String title, int fitScore, long daysLeft, boolean passed, List<String> notes) {
    }
}
