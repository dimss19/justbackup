/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

/**
 *
 * @author LENOVO
 */
import sesi.UserSession;
import java.sql.*;
import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;

public class profil extends javax.swing.JFrame {
    
    // Database connection
    private Connection conn;
    
    public profil() {
        // Cek apakah user sudah login
        if(!UserSession.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Silakan login terlebih dahulu!");
            new login().setVisible(true);
            this.dispose();
            return;
        }
        
        initComponents();
        setupDatabase();
        loadUserProfile();
        setupMenuByRole();
    }
    
    private void setupDatabase() {
        try {
            String url = "jdbc:mysql://localhost:3306/kasir";
            String user = "root";
            String pass = "";
            conn = DriverManager.getConnection(url, user, pass);
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error connecting to database: " + e.getMessage());
        }
    }
    
    private void loadUserProfile() {
        try {
            String query = "SELECT username, email, role FROM users WHERE id_user = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, UserSession.getUserId());
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                // Update labels dengan data dari database
                TUser.setText(rs.getString("username"));
                TEmail.setText(rs.getString("email"));
                TRole.setText(rs.getString("role").toUpperCase());
                
                // Update session jika perlu
                UserSession.setUsername(rs.getString("username"));
                UserSession.setRole(rs.getString("role"));
            }
            
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + e.getMessage());
        }
    }
    
    private void setupMenuByRole() {
        // Hide/show menu items berdasarkan role
        if(UserSession.isAdmin()) {
            // Menu untuk Admin
            JStock.setVisible(true);   // Admin bisa kelola stock
            Jkasir.setVisible(false);  // Admin tidak bisa akses kasir
            JRiwayat.setVisible(false); // Admin tidak bisa akses riwayat
            JProfil.setVisible(true);   // Admin bisa lihat profil
            
        } else if(UserSession.isKasir()) {
            // Menu untuk Kasir  
            JStock.setVisible(false);   // Kasir tidak bisa kelola stock
            Jkasir.setVisible(true);    // Kasir bisa akses kasir
            JRiwayat.setVisible(true);  // Kasir bisa lihat riwayat
            JProfil.setVisible(true);   // Kasir bisa lihat profil
        }
        
        // Set title
        this.setTitle("Profil - " + UserSession.getUsername() + " (" + UserSession.getRole().toUpperCase() + ")");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        TUser = new javax.swing.JLabel();
        TEmail = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        TRole = new javax.swing.JLabel();
        BLogout = new javax.swing.JButton();
        jMenuBar2 = new javax.swing.JMenuBar();
        MenuDropdown = new javax.swing.JMenu();
        JStock = new javax.swing.JMenuItem();
        Jkasir = new javax.swing.JMenuItem();
        JRiwayat = new javax.swing.JMenuItem();
        JProfil = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("NAMA");

        jLabel2.setText("EMAIL");

        TUser.setText("NAMA USER");

        TEmail.setText("EMAIL USER");

        jLabel5.setText("PROFIL");

        jLabel6.setText("ROLE");

        TRole.setText("ROLE USER");

        BLogout.setText("LOGOUT");
        BLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BLogoutActionPerformed(evt);
            }
        });

        MenuDropdown.setText("MENU");

        JStock.setText("KELOLA STOCK");
        JStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JStockActionPerformed(evt);
            }
        });
        MenuDropdown.add(JStock);

        Jkasir.setText("KASIR");
        Jkasir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JkasirActionPerformed(evt);
            }
        });
        MenuDropdown.add(Jkasir);

        JRiwayat.setText("RIWAYAT");
        JRiwayat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JRiwayatActionPerformed(evt);
            }
        });
        MenuDropdown.add(JRiwayat);

        JProfil.setText("PROFIL");
        JProfil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JProfilActionPerformed(evt);
            }
        });
        MenuDropdown.add(JProfil);

        jMenuBar2.add(MenuDropdown);

        setJMenuBar(jMenuBar2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(34, 34, 34)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(TUser, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(TEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(TRole, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(240, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BLogout)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(BLogout)
                .addGap(72, 72, 72)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(TUser))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(TEmail))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TRole)
                    .addComponent(jLabel6))
                .addContainerGap(63, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BLogoutActionPerformed
                                            
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Yakin ingin logout?", 
        "Konfirmasi Logout", 
        JOptionPane.YES_NO_OPTION);
        
    if(confirm == JOptionPane.YES_OPTION) {
        // Clear session
        UserSession.clear();
        
        JOptionPane.showMessageDialog(this, "Logout berhasil!");
        
        // Redirect ke login
        new login().setVisible(true);
        this.dispose();
    }

    }//GEN-LAST:event_BLogoutActionPerformed

    private void JStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JStockActionPerformed
        if(UserSession.canAccessStock()) {
            new kelola_stock().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk mengelola stock.");
        }
    }//GEN-LAST:event_JStockActionPerformed

    private void JkasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JkasirActionPerformed
        if(UserSession.canAccessKasir()) {
            new kasir().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk mengakses kasir.");
        }
    }//GEN-LAST:event_JkasirActionPerformed

    private void JRiwayatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JRiwayatActionPerformed
        if(UserSession.canAccessRiwayat()) {
            new riwayat().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk melihat riwayat.");
        }
    }//GEN-LAST:event_JRiwayatActionPerformed

    private void JProfilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JProfilActionPerformed
         // Sudah di profil, tidak perlu pindah
        JOptionPane.showMessageDialog(this, "Anda sudah berada di halaman profil.");
    }//GEN-LAST:event_JProfilActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(profil.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(profil.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(profil.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(profil.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new profil().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BLogout;
    private javax.swing.JMenuItem JProfil;
    private javax.swing.JMenuItem JRiwayat;
    private javax.swing.JMenuItem JStock;
    private javax.swing.JMenuItem Jkasir;
    private javax.swing.JMenu MenuDropdown;
    private javax.swing.JLabel TEmail;
    private javax.swing.JLabel TRole;
    private javax.swing.JLabel TUser;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JMenuBar jMenuBar2;
    // End of variables declaration//GEN-END:variables
}
