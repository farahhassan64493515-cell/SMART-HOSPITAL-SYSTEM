package gui;

import app.AppContext;
import exception.UnauthorizedAccessException;
import model.MedicalRecord;
import model.Prescription;
import model.QueueEntry;
import model.User;
import observer.ConsultationListener;
import observer.QueueListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardScreen extends javax.swing.JPanel implements QueueListener, ConsultationListener {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context;
    private final User loggedInUser;

    // Member 3 — live clinical flow widgets
    private JLabel waitingQueueNumLbl;
    private JLabel completedConsultsNumLbl;
    private JTextArea recentActivityArea;
    private int completedConsultationsCount = 0;
    // Member 2 — Front Desk widgets
    private JLabel patientsNumLbl;
    private JLabel todayApptsNumLbl;
    private JLabel cancellationsNumLbl;
    private javax.swing.JTable todayScheduleTable;

    public DashboardScreen(AppContext context, User loggedInUser) {
        initComponents();

        this.context = context;
        this.loggedInUser = loggedInUser;

        // header text
        welcomelbl.setText("Welcome Back, " + loggedInUser.getName() + "!");
        rolesubtitlelbl.setText("Signed in as " + loggedInUser.getRoleStr());

        // apply theme
        setBackground(AppTheme.BG_MAIN);
        jPanel1.setBackground(AppTheme.BG_MAIN);
        statsPanel.setBackground(AppTheme.BG_MAIN);

        AppTheme.styleTitleLabel(welcomelbl);
        AppTheme.styleMutedLabel(rolesubtitlelbl);

        // existing cards
        AppTheme.styleCard(userscountPanel);
        AppTheme.styleCard(deptscountPanel);
        AppTheme.styleCard(docscountPanel);
        AppTheme.styleMutedLabel(usercountlbl);
        AppTheme.styleMutedLabel(deptscountlbl);
        AppTheme.styleMutedLabel(docscountlbl);
        AppTheme.styleTitleLabel(usernumlbl);
        AppTheme.styleTitleLabel(deptsnumlbl);
        AppTheme.styleTitleLabel(docsnumlbl);

        initClinicalFlowSection();
        loadStats();
        wireClinicalObservers();
    }

    /**
     * Adds Member 3 widgets outside initComponents() so NetBeans Form Editor stays intact.
     */
    private void initClinicalFlowSection() {
        // Expand stats grid to fit the 2 new clinical flow cards alongside the existing 3
        statsPanel.setLayout(new GridLayout(2, 4, 16, 16));

        waitingQueueNumLbl = new JLabel("0", SwingConstants.CENTER);
        statsPanel.add(buildStatCard("Waiting Queue", waitingQueueNumLbl));

        completedConsultsNumLbl = new JLabel("0", SwingConstants.CENTER);
        statsPanel.add(buildStatCard("Completed Visits", completedConsultsNumLbl));
        // Member 2 — Front Desk cards
        patientsNumLbl = new JLabel("0", SwingConstants.CENTER);
        statsPanel.add(buildStatCard("Registered Patients", patientsNumLbl));
        todayApptsNumLbl = new JLabel("0", SwingConstants.CENTER);
        statsPanel.add(buildStatCard("Today's Appointments", todayApptsNumLbl));
        cancellationsNumLbl = new JLabel("0", SwingConstants.CENTER);
        statsPanel.add(buildStatCard("Cancellations Today", cancellationsNumLbl));

        // Recent Activity feed placed beneath the stats row
        recentActivityArea = new JTextArea(6, 40);
        recentActivityArea.setEditable(false);
        recentActivityArea.setLineWrap(true);
        recentActivityArea.setWrapStyleWord(true);
        recentActivityArea.setText("Live queue & consultation events will appear here.\n");

        JPanel activityPanel = new JPanel(new BorderLayout(4, 4));
        activityPanel.setBackground(AppTheme.BG_MAIN);
        activityPanel.setBorder(BorderFactory.createTitledBorder("Recent Activity (Live)"));
        activityPanel.add(new JScrollPane(recentActivityArea), BorderLayout.CENTER);

        // Re-wrap the existing NetBeans layout into a clean BorderLayout container
        removeAll();
        setLayout(new BorderLayout(12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBackground(AppTheme.BG_MAIN);
        top.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        top.add(jPanel1, BorderLayout.NORTH);
        top.add(statsPanel, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppTheme.BG_MAIN);
        center.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        // Member 2 — Today's Schedule table above Member 3's activity feed
        todayScheduleTable = new javax.swing.JTable();
        AppTheme.styleTable(todayScheduleTable);
        JPanel schedulePanel = new JPanel(new BorderLayout(4, 4));
        schedulePanel.setBackground(AppTheme.BG_MAIN);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Today's Schedule"));
        schedulePanel.add(new JScrollPane(todayScheduleTable), BorderLayout.CENTER);
        JPanel lists = new JPanel(new GridLayout(2, 1, 12, 12));
        lists.setOpaque(false);
        lists.add(schedulePanel);
        lists.add(activityPanel);
        center.add(lists, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel buildStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 4, 4));
        card.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        AppTheme.styleCard(card);

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        AppTheme.styleMutedLabel(titleLbl);
        AppTheme.styleTitleLabel(valueLabel);

        card.add(titleLbl);
        card.add(valueLabel);
        return card;
    }

    private void loadStats() {
        try {
            int users = context.getAuthService().getAllUsers().size();
            usernumlbl.setText(String.valueOf(users));
        } catch (UnauthorizedAccessException e) {
            usernumlbl.setText("-");
        }

        try {
            int depts = context.getDepartmentService().getAllDepartments().size();
            deptsnumlbl.setText(String.valueOf(depts));
        } catch (UnauthorizedAccessException e) {
            deptsnumlbl.setText("-");
        }

        try {
            int docs = context.getDoctorService().getAllDoctors().size();
            docsnumlbl.setText(String.valueOf(docs));
        } catch (UnauthorizedAccessException e) {
            docsnumlbl.setText("-");
        }

        // Initial waiting queue count from QueueService
        if (context.getQueueService() != null) {
            waitingQueueNumLbl.setText(String.valueOf(context.getQueueService().getWaitingQueue().size()));
        }
        // Member 2 — Front Desk numbers
        patientsNumLbl.setText(String.valueOf(FrontDeskStats.registeredPatientsCount(context)));
        todayApptsNumLbl.setText(String.valueOf(FrontDeskStats.todaysAppointmentsCount(context)));
        cancellationsNumLbl.setText(String.valueOf(FrontDeskStats.todaysCancellationsCount(context)));
        todayScheduleTable.setModel(FrontDeskStats.todaysScheduleModel(context));
    }

    private void wireClinicalObservers() {
        if (context.getQueueService() != null) {
            context.getQueueService().addListener(this);
        }
        if (context.getConsultationService() != null) {
            context.getConsultationService().addListener(this);
        }
    }

    private void appendActivity(String message) {
        String line = "[" + LocalTime.now().format(TIME_FMT) + "] " + message + "\n";
        recentActivityArea.insert(line, 0);
    }

    // ==================== QueueListener ====================
    @Override
    public void onQueueUpdated(List<QueueEntry> currentQueue) {
        SwingUtilities.invokeLater(() -> {
            waitingQueueNumLbl.setText(String.valueOf(currentQueue.size()));
            appendActivity("Queue updated — " + currentQueue.size() + " patient(s) waiting.");
        });
    }

    // ==================== ConsultationListener ====================
    @Override
    public void onConsultationCompleted(MedicalRecord record, Prescription prescription) {
        SwingUtilities.invokeLater(() -> {
            completedConsultationsCount++;
            completedConsultsNumLbl.setText(String.valueOf(completedConsultationsCount));
            String rxNote = (prescription != null) ? " | Rx " + prescription.getId() : "";
            appendActivity("Consultation completed — Record " + record.getId()
                    + " (" + record.getDiagnosis() + ")" + rxNote);
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {
        jPanel1 = new javax.swing.JPanel();
        welcomelbl = new javax.swing.JLabel();
        rolesubtitlelbl = new javax.swing.JLabel();
        statsPanel = new javax.swing.JPanel();
        userscountPanel = new javax.swing.JPanel();
        usercountlbl = new javax.swing.JLabel();
        usernumlbl = new javax.swing.JLabel();
        deptscountPanel = new javax.swing.JPanel();
        deptscountlbl = new javax.swing.JLabel();
        deptsnumlbl = new javax.swing.JLabel();
        docscountPanel = new javax.swing.JPanel();
        docscountlbl = new javax.swing.JLabel();
        docsnumlbl = new javax.swing.JLabel();

        welcomelbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        welcomelbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        welcomelbl.setText("Welcome Back, [Name]!");

        rolesubtitlelbl.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rolesubtitlelbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        rolesubtitlelbl.setText("Signed in as [Role]");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(welcomelbl)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(rolesubtitlelbl)))
                .addGap(255, 255, 255))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(welcomelbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rolesubtitlelbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        statsPanel.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        userscountPanel.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        usercountlbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        usercountlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        usercountlbl.setText("Users");
        usernumlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        usernumlbl.setText("0");

        javax.swing.GroupLayout userscountPanelLayout = new javax.swing.GroupLayout(userscountPanel);
        userscountPanel.setLayout(userscountPanelLayout);
        userscountPanelLayout.setHorizontalGroup(
            userscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(userscountPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(userscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(usernumlbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(usercountlbl, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE))
                .addContainerGap())
        );
        userscountPanelLayout.setVerticalGroup(
            userscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(userscountPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(usercountlbl)
                .addGap(18, 18, 18)
                .addComponent(usernumlbl)
                .addContainerGap(29, Short.MAX_VALUE))
        );
        statsPanel.add(userscountPanel);

        deptscountPanel.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        deptscountlbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        deptscountlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        deptscountlbl.setText("Departments");
        deptsnumlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        deptsnumlbl.setText("0");

        javax.swing.GroupLayout deptscountPanelLayout = new javax.swing.GroupLayout(deptscountPanel);
        deptscountPanel.setLayout(deptscountPanelLayout);
        deptscountPanelLayout.setHorizontalGroup(
            deptscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(deptscountPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(deptscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(deptscountlbl, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(deptsnumlbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        deptscountPanelLayout.setVerticalGroup(
            deptscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(deptscountPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(deptscountlbl)
                .addGap(18, 18, 18)
                .addComponent(deptsnumlbl)
                .addContainerGap(29, Short.MAX_VALUE))
        );
        statsPanel.add(deptscountPanel);

        docscountPanel.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        docscountlbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        docscountlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        docscountlbl.setText("Doctors");
        docsnumlbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        docsnumlbl.setText("0");

        javax.swing.GroupLayout docscountPanelLayout = new javax.swing.GroupLayout(docscountPanel);
        docscountPanel.setLayout(docscountPanelLayout);
        docscountPanelLayout.setHorizontalGroup(
            docscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(docscountPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(docscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(docscountlbl, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(docsnumlbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        docscountPanelLayout.setVerticalGroup(
            docscountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(docscountPanelLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(docscountlbl)
                .addGap(18, 18, 18)
                .addComponent(docsnumlbl)
                .addContainerGap(27, Short.MAX_VALUE))
        );
        statsPanel.add(docscountPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(statsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 681, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(statsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(223, Short.MAX_VALUE))
        );
    }// </editor-fold>

    // Variables declaration - do not modify
    private javax.swing.JPanel deptscountPanel;
    private javax.swing.JLabel deptscountlbl;
    private javax.swing.JLabel deptsnumlbl;
    private javax.swing.JPanel docscountPanel;
    private javax.swing.JLabel docscountlbl;
    private javax.swing.JLabel docsnumlbl;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel rolesubtitlelbl;
    private javax.swing.JPanel statsPanel;
    private javax.swing.JLabel usercountlbl;
    private javax.swing.JLabel usernumlbl;
    private javax.swing.JPanel userscountPanel;
    private javax.swing.JLabel welcomelbl;
    // End of variables declaration
}
