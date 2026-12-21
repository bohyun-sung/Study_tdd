package demo;

import java.nio.file.Path;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import demo.Domain.AnalysisReport;
import demo.Domain.CheckpointState;

/**
 * CLI entry point.
 *
 *   run     phase 1 only: model call -> tool call -> parse -> checkpoint, then PAUSE
 *   resume  phase 2 only: load the checkpoint -> tool compute -> validate -> report
 *   demo    run + resume back to back (default), showing the pause in between
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner runner() {
        return args -> {
            String mode = args.length > 0 ? args[0] : "demo";
            String checkpointArg = java.util.Arrays.stream(args).skip(1)
                    .filter(a -> !a.startsWith("--")).findFirst().orElse("checkpoint.json");
            Path checkpointFile = Path.of(checkpointArg);
            CheckpointStore store = new CheckpointStore(checkpointFile);
            PostingAnalysisGraph graph = new PostingAnalysisGraph(store);

            switch (mode) {
                case "run" -> runPhase1(graph);
                case "resume" -> runPhase2(graph, store);
                case "demo" -> {
                    runPhase1(graph);
                    System.out.println();
                    System.out.println("=== process boundary: everything below resumes from the checkpoint file ===");
                    System.out.println();
                    runPhase2(graph, store);
                }
                default -> System.out.println("Usage: run | resume | demo [checkpointFile]");
            }
        };
    }

    private void runPhase1(PostingAnalysisGraph graph) {
        System.out.println("== PHASE 1: model call -> tool call -> parse -> checkpoint ==");
        CheckpointState paused = graph.phase1().result(PostingAnalysisGraph.SAMPLE_INPUT).output();
        System.out.println("[phase1] extracted=" + paused.extracted());
        System.out.println("[phase1] tool invocations so far=" + graph.skillTools().invocations.get());
        System.out.println("[phase1] runId=" + paused.runId() + " pausedAtNode=" + paused.pausedAtNode());
    }

    private void runPhase2(PostingAnalysisGraph graph, CheckpointStore store) {
        System.out.println("== PHASE 2: resume -> tool compute -> validate -> report ==");
        CheckpointState resumed = store.load();
        System.out.println("[resume] loaded checkpoint runId=" + resumed.runId()
                + " pausedAtNode=" + resumed.pausedAtNode());
        AnalysisReport report = graph.phase2().result(resumed).output();
        System.out.println("[report] title=" + report.title());
        System.out.println("[report] fitScore=" + report.fitScore() + " daysLeft=" + report.daysLeft()
                + " passed=" + report.passed());
        System.out.println("[report] notes=" + report.notes());
    }
}
