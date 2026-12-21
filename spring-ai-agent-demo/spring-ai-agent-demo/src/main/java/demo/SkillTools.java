package demo;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * A regular Spring AI tool. The model may call it during the model step,
 * but the matching itself is plain deterministic code.
 */
public class SkillTools {

    /** Skills the sample candidate profile has. Sample data only. */
    static final List<String> PROFILE_SKILLS = List.of("Java", "Spring Boot", "SQL", "Git");

    public final AtomicInteger invocations = new AtomicInteger();

    @Tool(description = "Match a comma-separated list of required skills against the candidate profile")
    public String matchSkills(@ToolParam(description = "comma-separated required skills") String requiredSkillsCsv) {
        invocations.incrementAndGet();
        List<String> required = List.of(requiredSkillsCsv.split(",")).stream().map(String::trim).toList();
        List<String> matched = required.stream().filter(PROFILE_SKILLS::contains).toList();
        return "matched=" + String.join("|", matched) + ";required=" + String.join("|", required);
    }
}
