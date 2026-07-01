package com.example.pipeline;

import javafx.concurrent.Task;

import java.util.List;

/**
 * Runs a sequential pipeline using JavaFX Task<Void>.
 * Progress and message properties are JavaFX-thread-safe and can be bound directly.
 */
public class TaskPipeline extends Task<Void> {

    @SuppressWarnings("rawtypes")
    private final List<PipelineStep> steps;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public TaskPipeline(List<? extends PipelineStep<?, ?>> steps) {
        this.steps = (List<PipelineStep>) (List<?>) steps;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected Void call() throws Exception {
        updateProgress(0, 1.0);
        updateMessage("Preparing...");

        double completedWeight = 0.0;
        Object data = null;

        for (PipelineStep step : steps) {
            if (isCancelled()) break;

            updateMessage(step.name() + "...");
            data = step.execute(data);

            completedWeight += step.progressWeight();
            updateProgress(completedWeight, 1.0);
            updateMessage(step.name() + " done.");
        }

        if (!isCancelled()) {
            updateProgress(1.0, 1.0);
            updateMessage("Complete!");
        }
        return null;
    }
}
