package com.lending.ui;

import java.util.function.Consumer;

/** Runs a service call off the EDT and reports the result back on the EDT. */
public class UiWorker<T> extends javax.swing.SwingWorker<T, Void> {

    @FunctionalInterface
    public interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }

    private final ThrowingSupplier<T> task;
    private final Consumer<T> onSuccess;
    private final Consumer<Exception> onError;

    public UiWorker(ThrowingSupplier<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        this.task = task;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected T doInBackground() throws Exception {
        return task.get();
    }

    @Override
    protected void done() {
        try {
            T result = get();
            if (onSuccess != null) {
                onSuccess.accept(result);
            }
        } catch (java.util.concurrent.ExecutionException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            if (onError != null) {
                onError.accept(cause instanceof Exception exception ? exception : new RuntimeException(cause));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (onError != null) {
                onError.accept(e);
            }
        }
    }
}
