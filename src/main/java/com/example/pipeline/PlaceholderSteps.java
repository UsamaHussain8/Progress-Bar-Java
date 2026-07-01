package com.example.pipeline;

/**
 * Replace these with your real step implementations.
 * Each step receives the previous step's output as its input.
 *
 * Current weights: Load=20%, Process=50%, Save=30% (sum = 1.0)
 */
public class PlaceholderSteps {

    // Step 1 — no input yet, outputs a raw data string
    public static PipelineStep<Object, String> loadData() {
        return new PipelineStep<>() {
            @Override
            public String execute(Object input) throws Exception {
                Thread.sleep(800); // TODO: replace with real loading logic
                return "raw-data-payload";
            }
            @Override public String name()             { return "Load Data"; }
            @Override public double progressWeight()   { return 0.20; }
        };
    }

    // Step 2 — receives the string from step 1, outputs a processed integer
    public static PipelineStep<String, Integer> processData() {
        return new PipelineStep<>() {
            @Override
            public Integer execute(String input) throws Exception {
                Thread.sleep(2000); // TODO: replace with real processing logic
                return input.length(); // placeholder result
            }
            @Override public String name()             { return "Process Data"; }
            @Override public double progressWeight()   { return 0.50; }
        };
    }

    // Step 3 — receives the integer from step 2, no meaningful output
    public static PipelineStep<Integer, Void> saveResults() {
        return new PipelineStep<>() {
            @Override
            public Void execute(Integer input) throws Exception {
                Thread.sleep(1200); // TODO: replace with real save logic
                return null;
            }
            @Override public String name()             { return "Save Results"; }
            @Override public double progressWeight()   { return 0.30; }
        };
    }
}
