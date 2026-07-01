package com.example.view;

import atlantafx.base.theme.Styles;
import com.example.pipeline.FuturePipeline;
import com.example.pipeline.PlaceholderSteps;
import com.example.pipeline.PipelineStep;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class FutureProgressView extends VBox {

    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label percentLabel      = new Label("0%");
    private final Label statusLabel       = new Label("Ready.");
    private final Button startButton      = new Button("Start");
    private final Button cancelButton     = new Button("Cancel");

    private FuturePipeline currentPipeline;

    public FutureProgressView() {
        setSpacing(16);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(36));

        Label title = new Label("CompletableFuture Pipeline");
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

        startButton.setOnAction(e -> startPipeline());
        cancelButton.setOnAction(e -> { if (currentPipeline != null) currentPipeline.cancel(); });

        HBox buttons = new HBox(12, startButton, cancelButton);
        buttons.setAlignment(Pos.CENTER);

        getChildren().addAll(title, progressBar, percentLabel, statusLabel, buttons);
    }

    private void startPipeline() {
        List<? extends PipelineStep<?, ?>> steps = List.of(
            PlaceholderSteps.loadData(),
            PlaceholderSteps.processData(),
            PlaceholderSteps.saveResults()
        );

        currentPipeline = new FuturePipeline(steps);

        percentLabel.setText("0%");
        progressBar.progressProperty().bind(currentPipeline.progressProperty());
        statusLabel.textProperty().bind(currentPipeline.messageProperty());

        startButton.setDisable(true);
        cancelButton.setDisable(false);

        currentPipeline.setOnSucceeded(this::onFinished);
        currentPipeline.setOnCancelled(this::onFinished);
        currentPipeline.setOnFailed(ex -> onFinished());

        currentPipeline.start();
    }

    private void onFinished() {
        progressBar.progressProperty().unbind();
        startButton.setDisable(false);
        cancelButton.setDisable(true);
        currentPipeline = null;
    }
}
