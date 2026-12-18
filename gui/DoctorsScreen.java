package gui;

import app.AppContext;
import exception.EntityNotFoundException;
import exception.UnauthorizedAccessException;
import exception.ValidationException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Department;
import model.Doctor;
import model.User;
import model.WorkingHours;
import utility.Validator;

public class DoctorsScreen extends javax.swing.JPanel {
    
    private final AppContext context;
    private final User loggedInUser;
    
    //constructor
    public DoctorsScreen(AppContext context, User loggedInUser) {
        initComponents();
        this.context = context;
        this.loggedInUser = loggedInUser;

        // Apply theme
        setBackground(AppTheme.BG_MAIN);
        jPanel1.setBackground(AppTheme.BG_MAIN);
        AppTheme.styleTitleLabel(alldocslbl);
        AppTheme.styleHeadingLabel(doctorprofilelbl);
        AppTheme.styleHeadingLabel(docschedulelbl);

        namelbl.setFont(AppTheme.FONT_BODY);
        namelbl.setForeground(AppTheme.TEXT_PRIMARY);
        specialtylbl.setFont(AppTheme.FONT_BODY);
        specialtylbl.setForeground(AppTheme.TEXT_PRIMARY);
        rolelbl.setFont(AppTheme.FONT_BODY);
        rolelbl.setForeground(AppTheme.TEXT_PRIMARY);
        slotlbl.setFont(AppTheme.FONT_BODY);
        slotlbl.setForeground(AppTheme.TEXT_PRIMARY);
        feelbl.setFont(AppTheme.FONT_BODY);
        feelbl.setForeground(AppTheme.TEXT_PRIMARY);
        daylbl.setFont(AppTheme.FONT_BODY);
        daylbl.setForeground(AppTheme.TEXT_PRIMARY);
        startlbl.setFont(AppTheme.FONT_BODY);
        startlbl.setForeground(AppTheme.TEXT_PRIMARY);
        endlbl.setFont(AppTheme.FONT_BODY);
        endlbl.setForeground(AppTheme.TEXT_PRIMARY);

        AppTheme.styleTable(doctorTable);
        AppTheme.styleTable(scheduleTable);

        AppTheme.styleTextField(nametxt);
        AppTheme.styleTextField(specialtytxt);
        AppTheme.styleTextField(slottxt);
        AppTheme.styleTextField(feetxt);
        AppTheme.styleTextField(starttxt);
        AppTheme.styleTextField(endtxt);

        deptcmb.setFont(AppTheme.FONT_BODY);
        deptcmb.setForeground(AppTheme.TEXT_PRIMARY);
        deptcmb.setBackground(java.awt.Color.WHITE);

        jComboBox1.setFont(AppTheme.FONT_BODY);
        jComboBox1.setForeground(AppTheme.TEXT_PRIMARY);
        jComboBox1.setBackground(java.awt.Color.WHITE);

        AppTheme.stylePrimaryButton(registerbtn);
        AppTheme.styleSecondaryButton(activebtn);
        AppTheme.stylePrimaryButton(sethrsbtn);
        AppTheme.styleSecondaryButton(removedaybtn);

        loadDepartments();
        loadDays();
        loadTable();
    }
    
    private void loadDepartments() {
        deptcmb.removeAllItems();
        deptcmb.addItem("-- Select Department --");
        try {
            List<Department> activeDepts = context.getDepartmentService().getActiveDepartments();
            for (Department d : activeDepts) {
                deptcmb.addItem(d.getId() + " - " + d.getName());
            }
        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(this, "No permission to load departments.", "Access Denied", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDays() {
        jComboBox1.removeAllItems();
        for (DayOfWeek day : DayOfWeek.values()) {
            jComboBox1.addItem(day.name());
        }
    }

    private void loadTable() {
        DefaultTableModel model = (DefaultTableModel) doctorTable.getModel();
        model.setRowCount(0);
        try {
            List<Doctor> allDocs = context.getDoctorService().getAllDoctors();
            for (Doctor d : allDocs) {
                model.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getSpecialty(),
                    d.getDepartmentId(),
                    d.getSlotDurationMinutes(),
                    d.getConsultationFee(),
                    d.getActiveStatus() ? "Active" : "Inactive"
                });
            }
        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(
                this,
                "You do not have permission to view doctors.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadScheduleTable(String doctorId) {
        DefaultTableModel model = (DefaultTableModel) scheduleTable.getModel();
        model.setRowCount(0);
        try {
            Doctor d = context.getDoctorService().getDoctorById(doctorId);
            for (Map.Entry<DayOfWeek, WorkingHours> entry : d.getWorkingSchedule().entrySet()) {
                model.addRow(new Object[]{
                    entry.getKey().name(),
                    entry.getValue().getStartTime().toString(),
                    entry.getValue().getEndTime().toString()
                });
            }
        } catch (UnauthorizedAccessException | ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        doctorTable = new javax.swing.JTable();
        doctorprofilelbl = new javax.swing.JLabel();
        namelbl = new javax.swing.JLabel();
        nametxt = new javax.swing.JTextField();
        slotlbl = new javax.swing.JLabel();
        slottxt = new javax.swing.JTextField();
        activebtn = new javax.swing.JButton();
        specialtylbl = new javax.swing.JLabel();
        rolelbl = new javax.swing.JLabel();
        deptcmb = new javax.swing.JComboBox<>();
        registerbtn = new javax.swing.JButton();
        specialtytxt = new javax.swing.JTextField();
        feelbl = new javax.swing.JLabel();
        feetxt = new javax.swing.JTextField();
        docschedulelbl = new javax.swing.JLabel();
        daylbl = new javax.swing.JLabel();
        startlbl = new javax.swing.JLabel();
        endlbl = new javax.swing.JLabel();
        starttxt = new javax.swing.JTextField();
        endtxt = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        scheduleTable = new javax.swing.JTable();
        sethrsbtn = new javax.swing.JButton();
        removedaybtn = new javax.swing.JButton();
        alldocslbl = new javax.swing.JLabel();

        doctorTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Specialty", "Department", "Slot (min)", "Fee", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        doctorTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                doctorTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(doctorTable);

        doctorprofilelbl.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        doctorprofilelbl.setText("Doctor Profile:");

        namelbl.setText("Name:");

        nametxt.setEditable(false);
        nametxt.addActionListener(this::nametxtActionPerformed);

        slotlbl.setText("Slot time (mins):");

        activebtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        activebtn.setText("Activate/Deactivate Doctor");
        activebtn.addActionListener(this::activebtnActionPerformed);

        specialtylbl.setText("Specialty:");

        rolelbl.setText("Department:");

        deptcmb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Department --" }));

        registerbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        registerbtn.setText("Update Profile");
        registerbtn.addActionListener(this::registerbtnActionPerformed);

        specialtytxt.addActionListener(this::specialtytxtActionPerformed);

        feelbl.setText("Consultation Fee:");

        docschedulelbl.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        docschedulelbl.setText("Doctor Working Schedule:");

        daylbl.setText("Day:");

        startlbl.setText("Start:");

        endlbl.setText("End:");

        scheduleTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Day", "Start", "End"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scheduleTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                scheduleTableMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(scheduleTable);

        sethrsbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        sethrsbtn.setText("Set Working Hours");
        sethrsbtn.addActionListener(this::sethrsbtnActionPerformed);

        removedaybtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        removedaybtn.setText("Remove Day");
        removedaybtn.addActionListener(this::removedaybtnActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(docschedulelbl)
                            .addComponent(doctorprofilelbl)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(37, 37, 37)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addGroup(jPanel1Layout.createSequentialGroup()
                                                    .addComponent(startlbl)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(starttxt, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addComponent(sethrsbtn))
                                            .addGap(37, 37, 37)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(jPanel1Layout.createSequentialGroup()
                                                    .addComponent(endlbl)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(endtxt))
                                                .addComponent(removedaybtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                            .addGap(64, 64, 64)
                                            .addComponent(daylbl)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(specialtylbl)
                                        .addComponent(rolelbl)
                                        .addComponent(namelbl))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(nametxt, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(specialtytxt, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(jPanel1Layout.createSequentialGroup()
                                                    .addGap(61, 61, 61)
                                                    .addComponent(feelbl))
                                                .addGroup(jPanel1Layout.createSequentialGroup()
                                                    .addGap(68, 68, 68)
                                                    .addComponent(slotlbl)))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(slottxt, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(feetxt, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(deptcmb, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(116, 116, 116)
                                            .addComponent(registerbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(211, 211, 211)
                        .addComponent(activebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(40, 40, 40))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(activebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(doctorprofilelbl)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(nametxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(slotlbl)
                            .addComponent(slottxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(namelbl))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(feelbl)
                            .addComponent(feetxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(specialtytxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(specialtylbl))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(deptcmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rolelbl)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(75, 75, 75)
                        .addComponent(registerbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(docschedulelbl)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(daylbl)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(startlbl)
                                .addComponent(starttxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(endlbl)
                                .addComponent(endtxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(sethrsbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(removedaybtn, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        alldocslbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        alldocslbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        alldocslbl.setText("All Doctors");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(269, 269, 269)
                .addComponent(alldocslbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(alldocslbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>                        

    private void specialtytxtActionPerformed(java.awt.event.ActionEvent evt) {                                             
        // TODO add your handling code here:
    }                                            

    private void registerbtnActionPerformed(java.awt.event.ActionEvent evt) {                                            
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor first.", "No doctor selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = doctorTable.getValueAt(row, 0).toString();
        String specialty = specialtytxt.getText().trim();
        String selectedDept = deptcmb.getSelectedItem().toString();
        String slotStr = slottxt.getText().trim();
        String feeStr = feetxt.getText().trim();

        if (Validator.isEmpty(specialty)) {
            JOptionPane.showMessageDialog(this, "Please enter a specialty.", "Update Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedDept.equals("-- Select Department --")) {
            JOptionPane.showMessageDialog(this, "Please select a department.", "Update Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int slotMins;
        double fee;
        try {
            slotMins = Integer.parseInt(slotStr);
            fee = Double.parseDouble(feeStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Slot time must be an integer and fee must be a number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String deptId = selectedDept.split(" - ")[0];
        try {
            context.getDoctorService().updateDoctorProfile(id, specialty, deptId, slotMins, fee);
            loadTable();
            JOptionPane.showMessageDialog(this, "Doctor profile updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(this, "You do not have permission to update doctors.", "Access Denied", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Update Failed", JOptionPane.WARNING_MESSAGE);
        }
    }                                           

    private void activebtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor first.", "No doctor selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = doctorTable.getValueAt(row, 0).toString();
        String status = doctorTable.getValueAt(row, 6).toString(); // Status is column 6
        boolean newStatus = !status.equals("Active");

        try {
            context.getAuthService().setUserActiveStatus(id, newStatus);
            loadTable();
        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(this, "You do not have permission to change doctor status.", "Access Denied", JOptionPane.ERROR_MESSAGE);
        }
    }                                         

    private void nametxtActionPerformed(java.awt.event.ActionEvent evt) {                                        

    }                                       

    private void sethrsbtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int row = doctorTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor first.", "No doctor selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String docId = doctorTable.getValueAt(row, 0).toString();
        DayOfWeek day = DayOfWeek.valueOf(jComboBox1.getSelectedItem().toString());
        LocalTime start, end;
        try {
            start = LocalTime.parse(starttxt.getText().trim());
            end = LocalTime.parse(endtxt.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Use HH:mm format (e.g. 09:00 and 17:00).", "Invalid Time", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            context.getDoctorService().setDoctorWorkingHours(docId, day, start, end);
            loadScheduleTable(docId);
        } catch (UnauthorizedAccessException | ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Failed to Set Hours", JOptionPane.WARNING_MESSAGE);
        }
    }                                         

    private void removedaybtnActionPerformed(java.awt.event.ActionEvent evt) {                                             
        int docRow = doctorTable.getSelectedRow();
        int schedRow = scheduleTable.getSelectedRow();
        if (docRow == -1 || schedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor and a day in the schedule table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String docId = doctorTable.getValueAt(docRow, 0).toString();
        DayOfWeek day = DayOfWeek.valueOf(scheduleTable.getValueAt(schedRow, 0).toString());
        try {
            context.getDoctorService().removeDoctorWorkingDay(docId, day);
            loadScheduleTable(docId);
        } catch (UnauthorizedAccessException | ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Failed to Remove Day", JOptionPane.WARNING_MESSAGE);
        }
    }                                            

    private void doctorTableMouseClicked(java.awt.event.MouseEvent evt) {                                         
        int row = doctorTable.getSelectedRow();
        if (row == -1) return;

        String docId = doctorTable.getValueAt(row, 0).toString();
        nametxt.setText(doctorTable.getValueAt(row, 1).toString());
        specialtytxt.setText(doctorTable.getValueAt(row, 2).toString());
        String deptId = doctorTable.getValueAt(row, 3).toString();
        slottxt.setText(doctorTable.getValueAt(row, 4).toString());
        feetxt.setText(doctorTable.getValueAt(row, 5).toString());

        // Select matching department in combo box
        for (int i = 0; i < deptcmb.getItemCount(); i++) {
            if (deptcmb.getItemAt(i).startsWith(deptId + " - ")) {
                deptcmb.setSelectedIndex(i);
                break;
            }
        }

        loadScheduleTable(docId);
    }                                        

    private void scheduleTableMouseClicked(java.awt.event.MouseEvent evt) {                                           
        int row = scheduleTable.getSelectedRow();
        if (row == -1) return;

        jComboBox1.setSelectedItem(scheduleTable.getValueAt(row, 0).toString());
        starttxt.setText(scheduleTable.getValueAt(row, 1).toString());
        endtxt.setText(scheduleTable.getValueAt(row, 2).toString());
    }                                          


    // Variables declaration - do not modify                     
    private javax.swing.JButton activebtn;
    private javax.swing.JLabel alldocslbl;
    private javax.swing.JLabel daylbl;
    private javax.swing.JComboBox<String> deptcmb;
    private javax.swing.JLabel docschedulelbl;
    private javax.swing.JTable doctorTable;
    private javax.swing.JLabel doctorprofilelbl;
    private javax.swing.JLabel endlbl;
    private javax.swing.JTextField endtxt;
    private javax.swing.JLabel feelbl;
    private javax.swing.JTextField feetxt;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel namelbl;
    private javax.swing.JTextField nametxt;
    private javax.swing.JButton registerbtn;
    private javax.swing.JButton removedaybtn;
    private javax.swing.JLabel rolelbl;
    private javax.swing.JTable scheduleTable;
    private javax.swing.JButton sethrsbtn;
    private javax.swing.JLabel slotlbl;
    private javax.swing.JTextField slottxt;
    private javax.swing.JLabel specialtylbl;
    private javax.swing.JTextField specialtytxt;
    private javax.swing.JLabel startlbl;
    private javax.swing.JTextField starttxt;
    // End of variables declaration                   
}
