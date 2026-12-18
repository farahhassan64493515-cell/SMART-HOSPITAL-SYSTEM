package gui;

import app.AppContext;
import exception.UnauthorizedAccessException;
import exception.ValidationException;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Role;
import model.User;
import utility.Validator;

public class UsersScreen extends javax.swing.JPanel {
    private final AppContext context;
    private final User loggedInUser;
    //constructor
    public UsersScreen(AppContext context, User loggedInUser) {
        initComponents();
        
        this.context=context;
        this.loggedInUser=loggedInUser;
        
        // Apply theme
        setBackground(AppTheme.BG_MAIN);
        AppTheme.styleTitleLabel(alluserslbl);
        AppTheme.styleHeadingLabel(registeruserlbl);

        namelbl.setFont(AppTheme.FONT_BODY);
        namelbl.setForeground(AppTheme.TEXT_PRIMARY);
        usernamelbl.setFont(AppTheme.FONT_BODY);
        usernamelbl.setForeground(AppTheme.TEXT_PRIMARY);
        passwordlbl.setFont(AppTheme.FONT_BODY);
        passwordlbl.setForeground(AppTheme.TEXT_PRIMARY);
        confpasswordlbl.setFont(AppTheme.FONT_BODY);
        confpasswordlbl.setForeground(AppTheme.TEXT_PRIMARY);
        rolelbl.setFont(AppTheme.FONT_BODY);
        rolelbl.setForeground(AppTheme.TEXT_PRIMARY);
        
        AppTheme.styleTable(userTable);
        
        AppTheme.styleTextField(nametxt);
        AppTheme.styleTextField(usernametxt);
        AppTheme.styleTextField(passwordtxt);
        AppTheme.styleTextField(confpasswordtxt);
        rolecmb.setFont(AppTheme.FONT_BODY);
        rolecmb.setForeground(AppTheme.TEXT_PRIMARY);
        rolecmb.setBackground(java.awt.Color.WHITE);

        AppTheme.stylePrimaryButton(registerbtn);
        AppTheme.styleSecondaryButton(activebtn);
        
        //load table
        loadTable();
    }
    
    private void loadTable(){
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0);
        try{
            List<User> allUsers=context.getAuthService().getAllUsers();
            for(User u: allUsers){
                model.addRow(new Object[]{
                    u.getId(),
                    u.getName(),
                    u.getUsername(),
                    u.getRoleStr(),
                    u.getActiveStatus()?"Active":"Inactive"
                });
            }
        }catch(UnauthorizedAccessException e){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "You do not have permission to view users.",
                "Access Denied",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void clearFields(){
        nametxt.setText("");
        usernametxt.setText("");
        rolecmb.setSelectedItem("-- Select Role --");
        passwordtxt.setText("");
        confpasswordtxt.setText("");
    }

    private void registerbtnActionPerformed(java.awt.event.ActionEvent evt) {                                            
        String name=nametxt.getText().trim();
        String username=usernametxt.getText().trim();
        String password=new String(passwordtxt.getPassword());
        String confPassword=new String(confpasswordtxt.getPassword());
        String role=rolecmb.getSelectedItem().toString();
        if(!Validator.isValidPassword(password)){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Invalid Password Entered",
                "New User not registered",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        if(!Validator.isValidUsername(username)){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Invalid Username Entered",
                "New User not registered",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        if(Validator.isEmpty(name)){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Please enter the user's name",
                "New User not registered",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if(!Validator.isValidRole(role)){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Please select the user's role",
                "New User not registered",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if(!password.equals(confPassword)){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Passwords do not match, please re-enter the password",
                "New User not registered",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        Role r=Role.valueOf(role.toUpperCase());
        try{
            context.getAuthService().registerNewUser(name, username, password, r);
            clearFields();
            loadTable();
        }catch(UnauthorizedAccessException e){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "You do not have permission to register a new user.",
                "Access Denied",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
        } catch (ValidationException e) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "New User not registered",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );  
        }  
    }                                           
    
    private void activebtnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        int row = userTable.getSelectedRow();
        if(row==-1){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Please select a user first",
                "No user selected",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        String id = userTable.getValueAt(row, 0).toString();
        if (id.equals(loggedInUser.getId())) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "You cannot deactivate your own account.",
                "Action Not Allowed",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        String status=userTable.getValueAt(row, 4).toString();
        boolean newStatus=!status.equals("Active");
        try{
            context.getAuthService().setUserActiveStatus(id, newStatus);
            loadTable();
        }catch(UnauthorizedAccessException e){
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "You do not have permission to change user's active status.",
                "Access Denied",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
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

        jScrollPane1 = new javax.swing.JScrollPane();
        userTable = new javax.swing.JTable();
        alluserslbl = new javax.swing.JLabel();
        registeruserlbl = new javax.swing.JLabel();
        namelbl = new javax.swing.JLabel();
        nametxt = new javax.swing.JTextField();
        usernamelbl = new javax.swing.JLabel();
        usernametxt = new javax.swing.JTextField();
        activebtn = new javax.swing.JButton();
        passwordlbl = new javax.swing.JLabel();
        confpasswordlbl = new javax.swing.JLabel();
        passwordtxt = new javax.swing.JPasswordField();
        confpasswordtxt = new javax.swing.JPasswordField();
        rolelbl = new javax.swing.JLabel();
        rolecmb = new javax.swing.JComboBox<>();
        registerbtn = new javax.swing.JButton();

        userTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Username", "Role", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(userTable);

        alluserslbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        alluserslbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        alluserslbl.setText("All Users");

        registeruserlbl.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        registeruserlbl.setText("Register New User:");

        namelbl.setText("Name:");

        usernamelbl.setText("Username:");

        activebtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        activebtn.setText("Activate/Deactivate User");
        activebtn.addActionListener(this::activebtnActionPerformed);

        passwordlbl.setText("Password:");

        confpasswordlbl.setText("Confirm Password:");

        rolelbl.setText("Role:");

        rolecmb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Role --", "Accountant", "Admin", "Doctor", "Receptionist", "Pharmacist" }));

        registerbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        registerbtn.setText("Register New User");
        registerbtn.addActionListener(this::registerbtnActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(registeruserlbl)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(namelbl)
                                            .addComponent(passwordlbl)
                                            .addComponent(rolelbl))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                    .addComponent(nametxt)
                                                    .addComponent(passwordtxt, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE))
                                                .addGap(18, 18, 18)
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                    .addComponent(confpasswordlbl)
                                                    .addComponent(usernamelbl)))
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(rolecmb, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(41, 41, 41)
                                                .addComponent(registerbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(activebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(usernametxt, javax.swing.GroupLayout.DEFAULT_SIZE, 216, Short.MAX_VALUE)
                                            .addComponent(confpasswordtxt)))))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(299, 299, 299)
                                .addComponent(alluserslbl)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(49, 49, 49)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(alluserslbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(activebtn, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addComponent(registeruserlbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(namelbl)
                    .addComponent(nametxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(usernamelbl)
                    .addComponent(usernametxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(passwordlbl)
                    .addComponent(confpasswordlbl)
                    .addComponent(passwordtxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(confpasswordtxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rolelbl)
                            .addComponent(rolecmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(49, 49, 49))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(registerbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19))))
        );
    }// </editor-fold>                                                              

    

    // Variables declaration - do not modify                     
    private javax.swing.JButton activebtn;
    private javax.swing.JLabel alluserslbl;
    private javax.swing.JLabel confpasswordlbl;
    private javax.swing.JPasswordField confpasswordtxt;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel namelbl;
    private javax.swing.JTextField nametxt;
    private javax.swing.JLabel passwordlbl;
    private javax.swing.JPasswordField passwordtxt;
    private javax.swing.JButton registerbtn;
    private javax.swing.JLabel registeruserlbl;
    private javax.swing.JComboBox<String> rolecmb;
    private javax.swing.JLabel rolelbl;
    private javax.swing.JTable userTable;
    private javax.swing.JLabel usernamelbl;
    private javax.swing.JTextField usernametxt;
    // End of variables declaration                   
}
