package medcare;

import medcare.application.MedCareBootstrap;
import medcare.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Точка входа в настольное приложение MedCare. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Не удалось установить системный стиль интерфейса: "
                        + exception.getMessage());
            }

            MainFrame frame = new MainFrame(MedCareBootstrap.createApplication());
            frame.setVisible(true);
        });
    }
}
