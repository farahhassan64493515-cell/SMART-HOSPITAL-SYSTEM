package gui;

import app.AppContext;
import model.Role;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class MainShell extends JFrame {
    private final AppContext context;
    private final User loggedInUser;

    public MainShell(AppContext context, User loggedInUser) {
        super("CareFlow — Smart Hospital");
        if (context == null || loggedInUser == null) throw new IllegalArgumentException("Context and logged-in user are required.");
        this.context = context;
        this.loggedInUser = loggedInUser;
        buildLayout();
    }

    private void buildLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.BG_MAIN);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_CARD);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("Smart Hospital Management System");
        AppTheme.styleTitleLabel(title);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);
        JLabel user = new JLabel(loggedInUser.getName() + "  ·  " + loggedInUser.getRole());
        AppTheme.styleMutedLabel(user);
        JButton logout = new JButton("Log out");
        AppTheme.styleSecondaryButton(logout);
        logout.addActionListener(event -> {
            context.getAuthService().logout();
            dispose();
            new LoginScreen(context).setVisible(true);
        });
        userPanel.add(user);
        userPanel.add(logout);
        header.add(title, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        if (loggedInUser.getRole() == Role.ADMIN || loggedInUser.getRole() == Role.PHARMACIST
                || loggedInUser.getRole() == Role.ACCOUNTANT) {
            add(new PharmacyBillingPanel(context, loggedInUser), BorderLayout.CENTER);
        } else {
            JPanel welcome = new JPanel(new BorderLayout());
            welcome.setBackground(AppTheme.BG_MAIN);
            JLabel message = new JLabel("Welcome, " + loggedInUser.getName(), SwingConstants.CENTER);
            AppTheme.styleHeadingLabel(message);
            welcome.add(message, BorderLayout.CENTER);
            add(welcome, BorderLayout.CENTER);
        }

        if (loggedInUser.getRole() == Role.ADMIN || loggedInUser.getRole() == Role.DOCTOR
                || loggedInUser.getRole() == Role.RECEPTIONIST) {
            JButton clinical = new JButton("Open Queue & Consultation");
            AppTheme.stylePrimaryButton(clinical);
            clinical.addActionListener(event -> {
                ClinicalFlowFrame frame = new ClinicalFlowFrame(context.getQueueService(), context.getConsultationService());
                frame.setVisible(true);
            });
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
            footer.setBackground(AppTheme.BG_MAIN);
            footer.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
            footer.add(clinical);
            add(footer, BorderLayout.SOUTH);
        }

        setSize(1100, 700);
        setLocationRelativeTo(null);
    }
}
