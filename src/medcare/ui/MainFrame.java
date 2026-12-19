package medcare.ui;

import medcare.application.MedCareFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Главное окно объединяет картотеку и работу врача с планами лечения. */
@SuppressWarnings({"serial", "this-escape"})
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final PatientRegistryPanel patientRegistryPanel;

    public MainFrame(MedCareFacade facade) {
        super("MedCare — планы лечения пациентов");
        this.patientRegistryPanel = new PatientRegistryPanel(facade);
        buildUi();
    }

    private void buildUi() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(950, 650));
        setSize(1240, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 52, 78));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel brand = new JLabel("MedCare");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = new JLabel("  |  Планы лечения и координация этапов");
        subtitle.setForeground(new Color(220, 230, 240));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(brand, BorderLayout.WEST);
        left.add(subtitle, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        add(patientRegistryPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "  MedCare · Учебная модель. Данные хранятся в памяти до закрытия приложения.");
        footer.setBorder(new EmptyBorder(7, 10, 7, 10));
        footer.setForeground(new Color(95, 102, 112));
        add(footer, BorderLayout.SOUTH);
    }
}
