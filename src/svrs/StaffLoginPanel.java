package svrs;

import javax.swing.JButton;

/**
 * Staff Login Screen (JPanel form designed in NetBeans).
 * It only reads the username/password and shows messages; the actual
 * credential check is done by RentalGUI.authenticate().
 */
public final class StaffLoginPanel extends javax.swing.JPanel {
    private static final long serialVersionUID = 1L;
    // Action to run when "Sign in" is clicked (set by RentalGUI). Empty by default.
    private Runnable signInAction = () -> { };

    public StaffLoginPanel() {
        initComponents();   // builds the controls (NetBeans generated code)
        // Accessibility: names read by screen readers, labels linked to their fields
        username.getAccessibleContext().setAccessibleName("Staff username");
        password.getAccessibleContext().setAccessibleName("Staff password");
        usernameLabel.setLabelFor(username);
        passwordLabel.setLabelFor(password);
    }

    // RentalGUI registers its authenticate() method here
    void onSignIn(Runnable action) {
        signInAction = action;
    }

    String username() {
        return username.getText().trim();
    }

    // Returns the typed password as char[] and clears the field (safer than a String)
    char[] takePassword() {
        char[] entered = password.getPassword();
        password.setText("");
        return entered;
    }

    // Shows a red error message under the fields, e.g. wrong password
    void showError(String text) {
        loginMessage.setText(text);
        password.requestFocusInWindow();
    }

    // Clears the form (used when the staff member signs out)
    void reset() {
        username.setText("");
        password.setText("");
        loginMessage.setText(" ");
    }

    void focusUsername() {
        username.requestFocusInWindow();
    }

    JButton defaultButton() {
        return signIn;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        loginBanner = new javax.swing.JPanel();
        portalLabel = new javax.swing.JLabel();
        systemLabel = new javax.swing.JLabel();
        signInCard = new javax.swing.JPanel();
        signInHeading = new javax.swing.JLabel();
        usernameLabel = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        passwordLabel = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        loginMessage = new javax.swing.JLabel();
        signIn = new javax.swing.JButton();

        setBackground(new java.awt.Color(239, 244, 248));

        loginBanner.setBackground(new java.awt.Color(22, 36, 53));

        portalLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        portalLabel.setForeground(new java.awt.Color(154, 221, 209));
        portalLabel.setText("STAFF PORTAL");

        systemLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        systemLabel.setForeground(new java.awt.Color(255, 255, 255));
        systemLabel.setText("Smart Vehicle Rental System");

        javax.swing.GroupLayout loginBannerLayout = new javax.swing.GroupLayout(loginBanner);
        loginBanner.setLayout(loginBannerLayout);
        loginBannerLayout.setHorizontalGroup(
            loginBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(loginBannerLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(loginBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(portalLabel)
                    .addComponent(systemLabel))
                .addGap(0, 144, Short.MAX_VALUE))
        );
        loginBannerLayout.setVerticalGroup(
            loginBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(loginBannerLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addComponent(portalLabel)
                .addGap(3, 3, 3)
                .addComponent(systemLabel)
                .addGap(14, 14, 14))
        );

        signInCard.setBackground(new java.awt.Color(255, 255, 255));

        signInHeading.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        signInHeading.setForeground(new java.awt.Color(22, 36, 53));
        signInHeading.setText("Staff sign-in");

        usernameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        usernameLabel.setForeground(new java.awt.Color(22, 36, 53));
        usernameLabel.setText("Username");

        username.setColumns(18);

        passwordLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        passwordLabel.setForeground(new java.awt.Color(22, 36, 53));
        passwordLabel.setText("Password");

        password.setColumns(18);

        loginMessage.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        loginMessage.setForeground(new java.awt.Color(154, 39, 43));
        loginMessage.setText(" ");

        signIn.setBackground(new java.awt.Color(211, 240, 234));
        signIn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        signIn.setForeground(new java.awt.Color(0, 105, 99));
        signIn.setText("Sign in");
        signIn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signInActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout signInCardLayout = new javax.swing.GroupLayout(signInCard);
        signInCard.setLayout(signInCardLayout);
        signInCardLayout.setHorizontalGroup(
            signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(signInCardLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(signInHeading)
                    .addGroup(signInCardLayout.createSequentialGroup()
                        .addGroup(signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(usernameLabel)
                            .addComponent(passwordLabel))
                        .addGap(13, 13, 13)
                        .addGroup(signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(username, 115, 327, Short.MAX_VALUE)
                            .addComponent(password, 115, 327, Short.MAX_VALUE)))
                    .addComponent(loginMessage, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(signIn, 0, 399, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        signInCardLayout.setVerticalGroup(
            signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(signInCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(signInHeading)
                .addGap(14, 14, 14)
                .addGroup(signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(usernameLabel)
                    .addComponent(username, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(signInCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(passwordLabel)
                    .addComponent(password, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addComponent(loginMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(signIn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(loginBanner, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(signInCard, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(31, 31, 31))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(loginBanner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17)
                .addComponent(signInCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 56, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void signInActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signInActionPerformed
        // ActionListener of the Sign in button -> runs RentalGUI.authenticate()
        signInAction.run();
    }//GEN-LAST:event_signInActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel loginBanner;
    private javax.swing.JLabel loginMessage;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JLabel portalLabel;
    private javax.swing.JButton signIn;
    private javax.swing.JPanel signInCard;
    private javax.swing.JLabel signInHeading;
    private javax.swing.JLabel systemLabel;
    private javax.swing.JTextField username;
    private javax.swing.JLabel usernameLabel;
    // End of variables declaration//GEN-END:variables
}
