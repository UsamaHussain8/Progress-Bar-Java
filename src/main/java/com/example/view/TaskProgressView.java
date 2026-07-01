package com.example.view;

import atlantafx.base.theme.Styles;
import com.example.pipeline.PlaceholderSteps;
import com.example.pipeline.PipelineStep;
import com.example.pipeline.TaskPipeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class TaskProgressView extends VBox {

    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label percentLabel      = new Label("0%");
    private final Label statusLabel       = new Label("Ready.");
    private final Button startButton      = new Button("Start");
    private final Button cancelButton     = new Button("Cancel");

    private TaskPipeline currentTask;

    public TaskProgressView() {
        setSpacing(16);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(36));

        Label title = new Label("Task Pipeline");
        title.getStyleClass().add(Styles.TITLE_3);

        progressBar.setPrefWidth(460);
        progressBar.setPrefHeight(18);
        progressBar.getStyleClass().add(Styles.ACCENT);

        percentLabel.getStyleClass().add(Styles.TEXT_BOLD);

        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add(Styles.TEXT_MUTED);

        cancelButton.setDisable(true);
        cancelButton.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.DANGER);

        progressBar.progressProperty().addListener((obs, old, val) -> {
            double v = val.doubleValue();
            if (v >= 0) percentLabel.setText(String.format("%.0f%%", v * 100));
        });

        startButton.setOnAction(e -> startTask());
        cancelButton.setOnAction(e -> { if (currentTask != null) currentTask.cancel(); });

        HBox buttons = new HBox(12, startButton, cancelButton);
        buttons.setAlignment(Pos.CENTER);

        getChildren().addAll(title, progressBar, percentLabel, statusLabel, buttons);
    }

    private void startTask() {
        List<? extends PipelineStep<?, ?>> steps = List.of(
            PlaceholderSteps.loadData(),
            PlaceholderSteps.processData(),
            PlaceholderSteps.saveResults()
        );

        currentTask = new TaskPipeline(steps);

        percentLabel.setText("0%");
        progressBar.progressProperty().bind(currentTask.progressProperty());
        statusLabel.textProperty().bind(currentTask.messageProperty());

        startButton.setDisable(true);
        cancelButton.setDisable(false);

        currentTask.setOnSucceeded(e -> onFinished());
        currentTask.setOnCancelled(e -> {
            statusLabel.textProperty().unbind();
            statusLabel.setText("Cancelled.");
            onFinished();
        });
        currentTask.setOnFailed(e -> {
            statusLabel.textProperty().unbind();
            statusLabel.setText("Failed: " + currentTask.getException().getMessage());
            onFinished();
        });

        Thread t = new Thread(currentTask);
        t.setDaemon(true);
        t.start();
    }

    private void onFinished() {
        progressBar.progressProperty().unbind();
        startButton.setDisable(false);
        cancelButton.setDisable(true);
        currentTask = null;
    }
}
