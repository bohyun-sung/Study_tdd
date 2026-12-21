package demo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.agent.test.ScriptedChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;

import demo.Domain.AnalysisReport;
import demo.Domain.CheckpointState;
import demo.Domain.ExtractedPosting;
import demo.Domain.PostingInput;
import demo.Domain.ToolResult;
import demo.Domain.ValidationResult;

/**
 * The posting-analysis flow as a typed graph, split at a checkpoint.
 *
 * Phase 1 (generative):  buildPrompt -> modelCall (tool loop) -> parse -> checkpoint (PAUSE)
 * Phase 2 (deterministic): toolCompute -> validate -> report
 *
 * The split is the design point: the model only extracts and interprets,
 * while scores, dates and pass/fail decisions are computed by plain code
 * after the checkpoint, where they can be unit-tested and audited.
 */
public class PostingAnalysisGraph {

    private final SkillTools skillTools = new SkillTools();
    private final CheckpointStore checkpointStore;

    public PostingAnalysisGraph(CheckpointStore checkpointStore) {
        this.checkpointStore = checkpointStore;
    }

    public SkillTools skillTools() {
        return skillTools;
    }

    // ---------------------------------------------------------------- phase 1

    public Agent<PostingInput, CheckpointState> phase1() {
        // Offline scripted model: first reply is a tool call, second is the answer.
        // Swap this for a real ChatModel and the graph stays the same.
        ScriptedChatModel chatModel = new ScriptedChatModel()
                .replyWithToolCall("matchSkills", "{\"requiredSkillsCsv\":\"Java,Spring Boot,SQL,Kotlin\"}")
                .reply("required=Java|Spring Boot|SQL|Kotlin;preferred=AWS|LLM API;experience=1-3 years");

        Agent<String, String> modelAgent = ModelGraphAgent
                .builder(ToolCallLoop.create(), chatModel)
                .tools(skillTools)
                .build();

        Node<PostingInput, String> buildPrompt = AgentNodes.builder("buildPrompt")
                .inputType(PostingInput.class)
                .outputType(String.class)
                .action(input -> "Extract required skills, preferred skills and experience from this posting: "
                        + input.title() + " / " + input.body())
                .build();

        Node<String, String> modelCall = AgentNodes.subAgent("modelCall", modelAgent);

        Node<String, ExtractedPosting> parse = AgentNodes.builder("parse")
                .inputType(String.class)
                .outputType(ExtractedPosting.class)
                .action(PostingAnalysisGraph::parseExtraction)
                .build();

        Node<ExtractedPosting, CheckpointState> checkpoint = AgentNodes.builder("checkpoint")
                .inputType(ExtractedPosting.class)
                .outputType(CheckpointState.class)
                .action(extracted -> {
                    CheckpointState state = new CheckpointState(
                            UUID.randomUUID().toString(), SAMPLE_INPUT, extracted, "checkpoint");
                    checkpointStore.save(state);
                    System.out.println("[checkpoint] state saved to " + checkpointStore.file());
                    System.out.println("[checkpoint] PAUSED. The flow can resume later from this exact point.");
                    return state;
                })
                .build();

        Graph<PostingInput, CheckpointState> graph = Graph.sequence(buildPrompt)
                .then(modelCall).then(parse).then(checkpoint).build();
        return GraphAgent.builder(graph).build();
    }

    // ---------------------------------------------------------------- phase 2

    public Agent<CheckpointState, AnalysisReport> phase2() {
        Node<CheckpointState, ToolResult> toolCompute = AgentNodes.builder("toolCompute")
                .inputType(CheckpointState.class)
                .outputType(ToolResult.class)
                .action(state -> {
                    List<String> required = state.extracted().requiredSkills();
                    List<String> matched = required.stream().filter(SkillTools.PROFILE_SKILLS::contains).toList();
                    int fitScore = required.isEmpty() ? 0 : (int) Math.round(100.0 * matched.size() / required.size());
                    long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), state.input().deadline());
                    return new ToolResult(matched, fitScore, daysLeft);
                })
                .build();

        Node<ToolResult, ValidationResult> validate = AgentNodes.builder("validate")
                .inputType(ToolResult.class)
                .outputType(ValidationResult.class)
                .action(tool -> {
                    List<String> reasons = new ArrayList<>();
                    if (tool.fitScore() < 50) {
                        reasons.add("fit score below 50");
                    }
                    if (tool.daysLeft() < 0) {
                        reasons.add("deadline already passed");
                    }
                    if (tool.matchedSkills().isEmpty()) {
                        reasons.add("no required skill matched");
                    }
                    return new ValidationResult(reasons.isEmpty(), List.copyOf(reasons), tool);
                })
                .build();

        Node<ValidationResult, AnalysisReport> report = AgentNodes.builder("report")
                .inputType(ValidationResult.class)
                .outputType(AnalysisReport.class)
                .action(validation -> new AnalysisReport(
                        SAMPLE_INPUT.title(),
                        validation.toolResult().fitScore(),
                        validation.toolResult().daysLeft(),
                        validation.passed(),
                        validation.passed()
                                ? List.of("matched skills: " + validation.toolResult().matchedSkills())
                                : validation.reasons()))
                .build();

        Graph<CheckpointState, AnalysisReport> graph = Graph.sequence(toolCompute)
                .then(validate).then(report).build();
        return GraphAgent.builder(graph).build();
    }

    // ---------------------------------------------------------------- helpers

    static final PostingInput SAMPLE_INPUT = new PostingInput(
            "Sample Backend Engineer (Java/Spring Boot)",
            "Build analysis APIs with Java and Spring Boot. SQL and Git required. "
                    + "AWS and LLM API experience preferred. 1-3 years of backend experience.",
            LocalDate.now().plusDays(7));

    private static ExtractedPosting parseExtraction(String modelReply) {
        List<String> required = List.of();
        List<String> preferred = List.of();
        String experience = "";
        for (String part : modelReply.split(";")) {
            String[] kv = part.split("=", 2);
            if (kv.length != 2) {
                continue;
            }
            switch (kv[0].trim()) {
                case "required" -> required = List.of(kv[1].split("\\|"));
                case "preferred" -> preferred = List.of(kv[1].split("\\|"));
                case "experience" -> experience = kv[1].trim();
                default -> {
                }
            }
        }
        return new ExtractedPosting(required, preferred, experience);
    }
}
