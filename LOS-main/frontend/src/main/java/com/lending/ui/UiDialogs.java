package com.lending.ui;

import javax.swing.JOptionPane;

/** Small helpers for consistent dialogs and error display. */
public final class UiDialogs {

    private UiDialogs() {
    }

    public static void showError(java.awt.Component parent, String title, Throwable error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(java.awt.Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(java.awt.Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(java.awt.Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Returns the entered text, or null when the user cancels. */
    public static String askText(java.awt.Component parent, String title, String label, String initialValue) {
        Object value = JOptionPane.showInputDialog(parent, label, title,
                JOptionPane.QUESTION_MESSAGE, null, null, initialValue == null ? "" : initialValue);
        return value == null ? null : value.toString();
    }

    public static String askRequiredText(java.awt.Component parent, String title, String label) {
        while (true) {
            String value = askText(parent, title, label, "");
            if (value == null) {
                return null;
            }
            if (!value.isBlank()) {
                return value.trim();
            }
            showInfo(parent, title, "This field is required.");
        }
    }
}
