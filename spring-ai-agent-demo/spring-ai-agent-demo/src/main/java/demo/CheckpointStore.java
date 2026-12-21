 package demo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * File-based checkpoint store for the demo.
 *
 * Spring AI Agent ships a CheckpointFeature with in-memory and file stores.
 * This demo writes the checkpoint explicitly (plain JSON, no extra library)
 * so you can open the file and see exactly what state survives a pause:
 * the graph position (pausedAtNode) plus the typed node payloads so far.
 */
public class CheckpointStore {

    private final Path file;

    public CheckpointStore(Path file) {
        this.file = file;
    }

    public void save(Domain.CheckpointState state) {
        String json = """
                {
                  "runId": "%s",
                  "pausedAtNode": "%s",
                  "input": {
                    "title": "%s",
                    "body": "%s",
                    "deadline": "%s"
                  },
                  "extracted": {
                    "requiredSkills": %s,
                    "preferredSkills": %s,
                    "experience": "%s"
                  }
                }
                """.formatted(
                escape(state.runId()), escape(state.pausedAtNode()),
                escape(state.input().title()), escape(state.input().body()), state.input().deadline(),
                jsonArray(state.extracted().requiredSkills()), jsonArray(state.extracted().preferredSkills()),
                escape(state.extracted().experience()));
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Domain.CheckpointState load() {
        String json;
        try {
            json = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No checkpoint found at " + file + ". Run the 'run' phase first.", e);
        }
        Domain.PostingInput input = new Domain.PostingInput(
                stringField(json, "title"), stringField(json, "body"),
                LocalDate.parse(stringField(json, "deadline")));
        Domain.ExtractedPosting extracted = new Domain.ExtractedPosting(
                arrayField(json, "requiredSkills"), arrayField(json, "preferredSkills"),
                stringField(json, "experience"));
        return new Domain.CheckpointState(stringField(json, "runId"), input, extracted,
                stringField(json, "pausedAtNode"));
    }

    public Path file() {
        return file;
    }

    // Minimal JSON helpers: enough for this demo's own checkpoint format.

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String jsonArray(List<String> values) {
        return "[" + String.join(", ", values.stream().map(v -> "\"" + escape(v) + "\"").toList()) + "]";
    }

    private static String stringField(String json, String field) {
        String marker = "\"" + field + "\": \"";
        int start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalStateException("Checkpoint is missing field: " + field);
        }
        start += marker.length();
        StringBuilder out = new StringBuilder();
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                out.append(c).append(json.charAt(++i));
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return unescape(out.toString());
    }

    private static List<String> arrayField(String json, String field) {
        String marker = "\"" + field + "\": [";
        int start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalStateException("Checkpoint is missing field: " + field);
        }
        start += marker.length();
        int end = json.indexOf(']', start);
        String inside = json.substring(start, end).trim();
        if (inside.isEmpty()) {
            return List.of();
        }
        return java.util.Arrays.stream(inside.split(","))
                .map(s -> unescape(s.trim().replaceAll("^\"|\"$", "")))
                .toList();
    }
}
