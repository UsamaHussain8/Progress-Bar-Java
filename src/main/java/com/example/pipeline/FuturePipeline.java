package com.example.pipeline;

import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.List;
import java.util.concurrent.AtomicBoolean;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

/**
 * Runs a sequential pipeline using CompletableFuture chaining (thenApplyAsync).
 *
 * Cancellation note: calling cancel() sets a flag that is checked at every
 * step boundary. The currently running step always finishes before cancellation
 * takes effect — this is inherent to CompletableFuture (unlike Thread.interrupt).
 */
public class FuturePipeline {

    @SuppressWarnings("rawtypes")
    private final List<PipelineStep> steps;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private final DoubleProperty progress = new SimpleDoubleProperty(0.0);
    private final StringProperty message  = new SimpleStringProperty("Ready.");

    private Runnable           onSucceeded;
    private Consumer<Throwable> onFailed;
    private Runnable           onCancelled;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public FuturePipeline(List<? extends PipelineStep<?, ?>> steps) {
        this.steps = (List<PipelineStep>) (List<?>) steps;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void start() {
        cancelled.set(false);
        Platform.runLater(() -> {
            progress.set(0.0);
            message.set("Starting...");
        });

        // Pre-compute cumulative progress for each step so each lambda captures a final value.
        double runningWeight = 0.0;
        CompletableFuture<Object> chain = CompletableFuture.completedFuture(null);

        for (PipelineStep step : steps) {
            runningWeight += step.progressWeight();
            final double stepFinalProgress = runningWeight;

            chain = chain.thenApplyAsync(input -> {
                // Check for cancellation before starting this step
                if (cancelled.get()) {
                    throw new CancellationException("Cancelled before: " + step.name());
                }

                Platform.runLater(() -> message.set(step.name() + "..."));

                Object result;
                try {
                    result = step.execute(input);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new CancellationException("Interrupted during: " + step.name());
                } catch (Exception e) {
                    throw new RuntimeException("Failed at '" + step.name() + "'", e);
                }

                Platform.runLater(() -> {
                    progress.set(stepFinalProgress);
                    message.set(step.name() + " done.");
                });
                return result;
            });
        }

        chain.thenRun(() ->
            // Handles the case where cancel() was called after the last step completed
            Platform.runLater(() -> {
                if (cancelled.get()) {
                    message.set("Cancelled.");
                    if (onCancelled != null) onCancelled.run();
                } else {
                    message.set("Complete!");
                    if (onSucceeded != null) onSucceeded.run();
                }
            })
        ).exceptionally(ex -> {
            Throwable cause = unwrap(ex);
            boolean isCancellation = cause instanceof CancellationException || cancelled.get();
            Platform.runLater(() -> {
                if (isCancellation) {
                    message.set("Cancelled.");
                    if (onCancelled != null) onCancelled.run();
                } else {
                    message.set("Failed: " + cause.getMessage());
                    if (onFailed != null) onFailed.accept(cause);
                }
            });
            return null;
        });
    }

    /** Sets the cancellation flag. The current step will finish before it takes effect. */
    public void cancel() {
        cancelled.set(true);
    }

    private static Throwable unwrap(Throwable ex) {
        while (ex instanceof CompletionException && ex.getCause() != null) {
            ex = ex.getCause();
        }
        return ex;
    }

    public DoubleProperty progressProperty() { return progress; }
    public StringProperty  messageProperty()  { return message; }

    public void setOnSucceeded(Runnable handler)            { this.onSucceeded = handler; }
    public void setOnFailed(Consumer<Throwable> handler)    { this.onFailed    = handler; }
    public void setOnCancelled(Runnable handler)            { this.onCancelled = handler; }
}
