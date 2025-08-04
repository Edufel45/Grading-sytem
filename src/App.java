import utils.DBSetup;
import ui.AdminDashboard;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // Initialize database and tables
        DBSetup.init();

        // Launch Admin Dashboard GUI on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new AdminDashboard().setVisible(true);
        });
    }
}
