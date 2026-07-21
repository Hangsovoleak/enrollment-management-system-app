
import com.enrollment.view.LoginForm;
import javax.swing.*;

/**
 * Main application class running on UI Thread.
 */
public class Main {
    public static void main(String[] args) {
        // Set System Look & Feel if possible
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback gracefully
        }

        // Launch LoginForm
        SwingUtilities.invokeLater(() -> {
            LoginForm login = new LoginForm();
            login.setVisible(true);
        });
    }
}
