package com.example;

import com.example.view.FutureProgressView;
import com.example.view.TaskProgressView;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainView {

    private final Stage stage;

    public MainView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
            new Tab("Task",                new TaskProgressView()),
            new Tab("CompletableFuture",   new FutureProgressView())
        );

        stage.setTitle("Progress Bar Demo");
        stage.setScene(new Scene(tabPane, 560, 300));
        stage.show();
    }
}
