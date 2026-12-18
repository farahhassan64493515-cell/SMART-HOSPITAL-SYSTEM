package gui;

import app.AppContext;
import exception.EntityNotFoundException;
import exception.UnauthorizedAccessException;
import exception.ValidationException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Department;
import model.User;
import utility.Validator;

public class DepartmentScreen extends javax.swing.JPanel {
    private final AppContext context;
    private final User loggedInUser;
    
    ///constructor
    public DepartmentScreen(AppContext context, User loggedInUser) {
        initComponents();
        
        this.context=context;
        this.loggedInUser=loggedInUser;
        
        // Apply theme
        setBackground(AppTheme.BG_MAIN);
        jPanel1.setBackground(AppTheme.BG_MAIN);
        AppTheme.styleTitleLabel(alldeptslbl);
        AppTheme.styleHeadingLabel(registeruserlbl);

        namelbl.setFont(AppTheme.FONT_BODY);
        namelbl.setForeground(AppTheme.TEXT_PRIMARY);
        descriptionlbl.setFont(AppTheme.FONT_BODY);
        descriptionlbl.setForeground(AppTheme.TEXT_PRIMARY);

        AppTheme.styleTable(deptTable);
        AppTheme.styleTextField(nametxt);
        AppTheme.styleTextField(descriptiontxt);

        AppTheme.stylePrimaryButton(addbtn);
        AppTheme.styleSecondaryButton(updatebtn);
        AppTheme.styleSecondaryButton(activebtn);
        AppTheme.styleSecondaryButton(clearbtn);

        loadTable();
    }
    
    private void loadTable(){
        DefaultTableModel model = (DefaultTableModel) deptTable.getModel();
        model.setRowCount(0);
        try{
            List<Department> allDepts=context.getDepartmentService().getAllDepartments();
            for(Department d: allDepts){
                model.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getDescription(),
                    d.getActiveStatus()?"Active":"Inactive"
                });
            }
        }catch(UnauthorizedAccessException e){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "You do not have permission to view departments.",
                "Access Denied",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void clearFields(){
        nametxt.setText("");
        descriptiontxt.setText("");
        
    }

    private void activebtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int row = deptTable.getSelectedRow();
        if(row==-1){
            JOptionPane.showMessageDialog(
                this,
                "Please select a department first",
                "No department selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = deptTable.getValueAt(row, 0).toString();
        String status=deptTable.getValueAt(row, 3).toString();
        boolean newStatus=!status.equals("Active");
        try{
            context.getDepartmentService().setDepartmentActiveStatus(id, newStatus);
            loadTable();
        }catch(UnauthorizedAccessException e){
            JOptionPane.showMessageDialog(
                this,
                "You do not have permission to change department's active status.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );
        }catch (ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Status Update Failed",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }                                         

    private void addbtnActionPerformed(java.awt.event.ActionEvent evt) {                                       
        String name=nametxt.getText().trim();
        String description=descriptiontxt.getText().trim();
        
        if(Validator.isEmpty(name)){
            JOptionPane.showMessageDialog(
                this,
                "Please enter the department's name",
                "New department not added",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if(description==null){
            JOptionPane.showMessageDialog(
                this,
                "Please enter the department's description",
                "New department not added",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        try{
            context.getDepartmentService().createDepartment(name, description);
            clearFields();
            loadTable();
        }catch(UnauthorizedAccessException e){
            JOptionPane.showMessageDialog(
                this,
                "You do not have permission to add a new department.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "New department not added",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }                                      

    private void updatebtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int row = deptTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a department to update.",
                "No department selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = deptTable.getValueAt(row, 0).toString();
        String name = nametxt.getText().trim();
        String description = descriptiontxt.getText().trim();

        if (Validator.isEmpty(name)) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter the department's name.",
                "Update Failed",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            context.getDepartmentService().updateDepartment(id, name, description);
            clearFields();
            loadTable();
        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(
                this,
                "You do not have permission to update departments.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (ValidationException | EntityNotFoundException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Update Failed",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }                                         

    private void clearbtnActionPerformed(java.awt.event.ActionEvent evt) {                                         
        clearFields();
        deptTable.clearSelection();
    }                                        

    private void deptTableMouseClicked(java.awt.event.MouseEvent evt) {
        int row = deptTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        Object nameVal = deptTable.getValueAt(row, 1);
        Object descVal = deptTable.getValueAt(row, 2);
        nametxt.setText(nameVal != null ? nameVal.toString() : "");
        descriptiontxt.setText(descVal != null ? descVal.toString() : "");
    }

    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        usernametxt = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        deptTable = new javax.swing.JTable();
        alldeptslbl = new javax.swing.JLabel();
        registeruserlbl = new javax.swing.JLabel();
        namelbl = new javax.swing.JLabel();
        nametxt = new javax.swing.JTextField();
        descriptionlbl = new javax.swing.JLabel();
        activebtn = new javax.swing.JButton();
        addbtn = new javax.swing.JButton();
        updatebtn = new javax.swing.JButton();
        clearbtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        descriptiontxt = new javax.swing.JTextField();

        deptTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Description", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        deptTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                deptTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(deptTable);

        alldeptslbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        alldeptslbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        alldeptslbl.setText("All Departments");

        registeruserlbl.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        registeruserlbl.setText("Department Details:");

        namelbl.setText("Name:");

        descriptionlbl.setText("Description:");

        activebtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        activebtn.setText("Activate/Deactivate Department");
        activebtn.addActionListener(this::activebtnActionPerformed);

        addbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        addbtn.setText("Add Department");
        addbtn.addActionListener(this::addbtnActionPerformed);

        updatebtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        updatebtn.setText("Update Department");
        updatebtn.addActionListener(this::updatebtnActionPerformed);

        clearbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        clearbtn.setText("Clear Fields");
        clearbtn.addActionListener(this::clearbtnActionPerformed);

        jScrollPane2.setViewportView(descriptiontxt);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(registeruserlbl))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addComponent(namelbl))
                            .addComponent(descriptionlbl))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(nametxt)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(addbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(updatebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(107, 107, 107)
                                .addComponent(clearbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(39, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(271, 271, 271)
                        .addComponent(alldeptslbl))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(240, 240, 240)
                        .addComponent(activebtn)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(alldeptslbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(activebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(registeruserlbl)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(namelbl)
                            .addComponent(nametxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(descriptionlbl)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(addbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(updatebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(clearbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(163, 163, 163))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 499, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>                        
                                                          


    // Variables declaration - do not modify                     
    private javax.swing.JButton activebtn;
    private javax.swing.JButton addbtn;
    private javax.swing.JLabel alldeptslbl;
    private javax.swing.JButton clearbtn;
    private javax.swing.JTable deptTable;
    private javax.swing.JLabel descriptionlbl;
    private javax.swing.JTextField descriptiontxt;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel namelbl;
    private javax.swing.JTextField nametxt;
    private javax.swing.JLabel registeruserlbl;
    private javax.swing.JButton updatebtn;
    private javax.swing.JTextField usernametxt;
    // End of variables declaration                             
}
