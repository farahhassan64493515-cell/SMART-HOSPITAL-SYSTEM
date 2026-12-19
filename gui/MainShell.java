package gui;

import app.AppContext;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.User;

public class MainShell extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainShell.class.getName());
    
    private final AppContext context;
    private final User loggedInUser;
            
    //constructor
    public MainShell(AppContext context, User loggedInUser) {
        initComponents();
        
        this.context=context;
        this.loggedInUser=loggedInUser;
        
        namelbl.setText(loggedInUser.getName());
        rolelbl.setText(loggedInUser.getRoleStr());
        
        setSize(1100, 680);
        setLocationRelativeTo(null);
        
        //------apply theme--------
        getContentPane().setBackground(AppTheme.BG_MAIN);

        sidebarPanel.setBackground(AppTheme.SIDEBAR_BG);
        navPanel.setBackground(AppTheme.SIDEBAR_BG);

        brandlbl.setFont(AppTheme.FONT_HEADING);
        brandlbl.setForeground(AppTheme.SIDEBAR_TEXT_ACTIVE);

        userinfolbl.setFont(AppTheme.FONT_BUTTON);
        userinfolbl.setForeground(AppTheme.SIDEBAR_TEXT_ACTIVE);

        usernamelbl.setFont(AppTheme.FONT_SMALL);
        usernamelbl.setForeground(AppTheme.SIDEBAR_TEXT);
        userrolelbl.setFont(AppTheme.FONT_SMALL);
        userrolelbl.setForeground(AppTheme.SIDEBAR_TEXT);

        namelbl.setFont(AppTheme.FONT_BODY);
        namelbl.setForeground(AppTheme.SIDEBAR_TEXT_ACTIVE);
        rolelbl.setFont(AppTheme.FONT_BODY);
        rolelbl.setForeground(AppTheme.SIDEBAR_TEXT_ACTIVE);

        AppTheme.styleDangerButton(logoutbtn);

        mainPanel.setBackground(AppTheme.BG_MAIN);
        contentPanel.setBackground(AppTheme.BG_MAIN);
        headerPanel.setBackground(AppTheme.BG_CARD);
        
        //display screen
        buildNavigation();
        showScreen(new DashboardScreen(context, loggedInUser),"Dashboard");
    }
    
    
    private void showScreen(JPanel screen, String title){
        contentPanel.removeAll();
        contentPanel.add(screen, BorderLayout.CENTER);
        pagetitlelbl.setText(title);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void addNavButton(String label, Runnable onClick) {
        JButton btn = new JButton(label);
        btn.setFont(AppTheme.FONT_BUTTON);
        btn.setForeground(AppTheme.SIDEBAR_TEXT);
        btn.setBackground(AppTheme.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> onClick.run());
        navPanel.add(btn);
    }

    /** Opens the shared queue-and-consultation workflow without closing the main shell. */
    private void openClinicalFlow() {
        ClinicalFlowFrame clinicalFlow = new ClinicalFlowFrame(
                context.getQueueService(), context.getConsultationService());
        clinicalFlow.setVisible(true);
    }

    private void buildNavigation() {
        navPanel.removeAll();
        // Available to all roles
        addNavButton("Dashboard", () -> showScreen(new DashboardScreen(context, loggedInUser), "Dashboard"));
        //select which buttons to display (which operations can be done) based on user's role
        switch (loggedInUser.getRole()) {
            case ADMIN:
                addNavButton("Users", () -> showScreen(new UsersScreen(context, loggedInUser), "Users"));
                addNavButton("Departments", () -> showScreen(new DepartmentScreen(context), "Departments"));
                addNavButton("Doctors & Schedules", () -> showScreen(
                        new DoctorsScreen(context, loggedInUser), "Doctors & Schedules"));
                addNavButton("Patients", () -> showScreen(new PatientPanel(context), "Patients"));
                addNavButton("Appointments", () -> showScreen(new AppointmentPanel(context), "Appointments"));
                addNavButton("Clinical Flow", this::openClinicalFlow);
                addNavButton("Pharmacy & Billing", () -> showScreen(
                        new PharmacyBillingPanel(context, loggedInUser), "Pharmacy & Billing"));
                addNavButton("Reports", () -> showScreen(
                        new ReportsScreen(context, loggedInUser), "Reports"));
                break;

            case RECEPTIONIST:
                addNavButton("Patients", () -> showScreen(new PatientPanel(context), "Patients"));
                addNavButton("Appointments", () -> showScreen(new AppointmentPanel(context), "Appointments"));
                addNavButton("Queue & Check-In", this::openClinicalFlow);
                break;

            case DOCTOR:
                addNavButton("Queue & Consultations", this::openClinicalFlow);
                addNavButton("My Schedule", () -> showScreen(new WeeklySchedulePanel(context, loggedInUser.getId()), "My Schedule"));
                break;

            case PHARMACIST:
                addNavButton("Pharmacy", () -> showScreen(
                        new PharmacyBillingPanel(context, loggedInUser), "Pharmacy"));
                break;

            case ACCOUNTANT:
                addNavButton("Billing", () -> showScreen(
                        new PharmacyBillingPanel(context, loggedInUser), "Billing"));
                addNavButton("Financial Reports", () -> showScreen(new ReportsScreen(context, loggedInUser), "Financial Reports"));
                break;
        }

        navPanel.revalidate();
        navPanel.repaint();
    }


    private void logoutbtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        context.getAuthService().logout();
        LoginScreen login = new LoginScreen(context);
        login.setVisible(true);
        this.dispose();
    }    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        brandlbl = new javax.swing.JLabel();
        navPanel = new javax.swing.JPanel();
        userinfolbl = new javax.swing.JLabel();
        logoutbtn = new javax.swing.JButton();
        usernamelbl = new javax.swing.JLabel();
        userrolelbl = new javax.swing.JLabel();
        namelbl = new javax.swing.JLabel();
        rolelbl = new javax.swing.JLabel();
        mainPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        pagetitlelbl = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sidebarPanel.setMaximumSize(new java.awt.Dimension(230, 32767));
        sidebarPanel.setMinimumSize(new java.awt.Dimension(220, 100));

        brandlbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        brandlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        brandlbl.setText("Smart Hospital");

        navPanel.setLayout(new javax.swing.BoxLayout(navPanel, javax.swing.BoxLayout.Y_AXIS));

        userinfolbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        userinfolbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        userinfolbl.setText("User Info");

        logoutbtn.setText("Log Out");
        logoutbtn.addActionListener(this::logoutbtnActionPerformed);

        usernamelbl.setText("Name:");

        userrolelbl.setText("Role:");

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(brandlbl, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sidebarPanelLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(navPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(logoutbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(userinfolbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(usernamelbl)
                            .addComponent(userrolelbl))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(namelbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(rolelbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(brandlbl, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(navPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(userinfolbl)
                .addGap(18, 18, 18)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(usernamelbl)
                    .addComponent(namelbl))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(userrolelbl)
                    .addComponent(rolelbl))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addComponent(logoutbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pagetitlelbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pagetitlelbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pagetitlelbl, javax.swing.GroupLayout.DEFAULT_SIZE, 433, Short.MAX_VALUE)
                .addContainerGap())
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pagetitlelbl)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        contentPanel.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );

        pack();
    }// </editor-fold>                                                             


    // Variables declaration - do not modify                     
    private javax.swing.JLabel brandlbl;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton logoutbtn;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JLabel namelbl;
    private javax.swing.JPanel navPanel;
    private javax.swing.JLabel pagetitlelbl;
    private javax.swing.JLabel rolelbl;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JLabel userinfolbl;
    private javax.swing.JLabel usernamelbl;
    private javax.swing.JLabel userrolelbl;
    // End of variables declaration                   
}
