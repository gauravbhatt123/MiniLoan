package com.lending;

import com.lending.model.UtilityRun;
import com.lending.ui.MainFrame;
import com.lending.ui.UiServices;
import com.lending.util.AppConfig;
import com.lending.util.DatabaseUtil;
import com.lending.util.UtilityScheduler;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Entry point for the desktop application.
 *
 * Startup order:
 *   1. load and validate configuration
 *   2. check the database is reachable and the schema exists
 *   3. start the two background utilities
 *   4. open the Swing main window
 *   5. on exit, stop the scheduler cleanly
 */
public class SwingMain {

    public static void main(String[] args) {
        exitIfConfigurationInvalid();
        exitIfDatabaseUnavailable();
        setLookAndFeel();

        UiServices services = new UiServices();
        UtilityScheduler scheduler = new UtilityScheduler(
                () -> services.overdueReviews.run(UtilityRun.TRIGGER_SCHEDULER),
                () -> services.corePush.run(UtilityRun.TRIGGER_SCHEDULER));
        Runtime.getRuntime().addShutdownHook(new Thread(scheduler::shutdown));
        scheduler.start();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(services);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    scheduler.shutdown();
                }
            });
            frame.setVisible(true);
        });
    }

    private static void exitIfConfigurationInvalid() {
        try {
            AppConfig.load();
            List<String> configErrors = AppConfig.validate();
            if (configErrors.isEmpty()) {
                return;
            }
            showStartupError("Configuration problems found in application.properties:\n\n"
                    + String.join("\n", configErrors));
        } catch (RuntimeException e) {
            showStartupError("Could not load configuration:\n" + e.getMessage());
        }
        System.exit(1);
    }

    private static void exitIfDatabaseUnavailable() {
        try {
            DatabaseUtil.verifySchema();
        } catch (SQLException e) {
            showStartupError("Cannot use the database at " + AppConfig.getString("db.url")
                    + "\n\nReason: " + e.getMessage()
                    + "\n\nCheck that MySQL is running, the credentials in application-local.properties are correct, "
                    + "and sql/schema.sql has been run.");
            System.exit(1);
        }
    }

    private static void showStartupError(String message) {
        try {
            JOptionPane.showMessageDialog(null, message, "Startup Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ignored) {
            System.err.println(message);
        }
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the default look and feel if the system one is unavailable.
        }
    }
}
