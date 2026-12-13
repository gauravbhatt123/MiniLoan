package com.lending.ui;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.function.Consumer;

/** Base panel with the shared services and a small worker helper. */
public abstract class UiPanel extends JPanel implements Refreshable {

    protected final UiServices services;

    protected UiPanel(UiServices services) {
        this.services = services;
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }

    @Override
    public void refresh() {
    }

    protected void runVoidTask(String busyMessage, UiWorker.ThrowingRunnable task,
                               Consumer<Exception> onError) {
        java.awt.Cursor oldCursor = getCursor();
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new UiWorker<Void>(() -> {
            task.run();
            return null;
        }, result -> {
            setCursor(oldCursor);
        }, error -> {
            setCursor(oldCursor);
            UiDialogs.showError(this, busyMessage, error);
            if (onError != null) {
                onError.accept(error);
            }
        }).execute();
    }

    protected <T> void runTask(String busyMessage, UiWorker.ThrowingSupplier<T> task,
                               Consumer<T> onSuccess, Consumer<Exception> onError) {
        java.awt.Cursor oldCursor = getCursor();
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new UiWorker<>(task, result -> {
            setCursor(oldCursor);
            onSuccess.accept(result);
        }, error -> {
            setCursor(oldCursor);
            UiDialogs.showError(this, busyMessage, error);
            if (onError != null) {
                onError.accept(error);
            }
        }).execute();
    }
}
