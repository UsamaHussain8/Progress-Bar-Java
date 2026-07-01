package com.example;

import javafx.concurrent.Task;

public class BackgroundTask extends Task<Void> {

    private static final int TOTAL_STEPS = 100;

    @Override
    protected Void call() throws Exception {
        for (int i = 1; i <= TOTAL_STEPS; i++) {
            if (isCancelled()) break;

            // Replace this with your real work
            Thread.sleep(50);

            updateProgress(i, TOTAL_STEPS);
            updateMessage("Processing step " + i + " of " + TOTAL_STEPS + "...");
        }
        updateMessage("Done!");
        return null;
    }
}
