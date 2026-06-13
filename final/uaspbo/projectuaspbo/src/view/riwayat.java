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
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Date;

public class riwayat extends javax.swing.JFrame {
    
    private Connection conn;
    private DefaultTableModel tableModel;
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;
    
    public riwayat() {
        initComponents();
        setupDatabase();
        setupTable();
        setupFormat();
        createTransactionTable(); // Buat tabel transaksi jika belum ada
        loadRiwayatTransaksi();
        
        // Set title dengan info user jika logged in
        if(UserSession.isLoggedIn()) {
            this.setTitle("Riwayat Transaksi - " + UserSession.getUsername() + " (" + UserSession.getRole().toUpperCase() + ")");
        } else {
            this.setTitle("Riwayat Transaksi");
        }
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
    
    private void setupTable() {
        // Update model sesuai dengan kolom yang ada di design
        String[] columnNames = {"ID_PENJUALAN", "JUMLAH_BARANG", "TOTAL PEMBELIAN"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TabelRiwayat.setModel(tableModel);
        
        // Set column widths
        TabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(120);
        TabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(150);
        TabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(150);
    }
    
    private void setupFormat() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    }
    
    private void createTransactionTable() {
        try {
            // Buat tabel transaksi_log untuk menyimpan riwayat
            String createTableQuery = "CREATE TABLE IF NOT EXISTS transaksi_log (" +
                    "id_transaksi INT AUTO_INCREMENT PRIMARY KEY, " +
                    "tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "kasir VARCHAR(100), " +
                    "total_harga INT, " +
                    "total_barang INT, " +
                    "items_detail TEXT, " +
                    "status VARCHAR(20) DEFAULT 'completed'" +
                    ")";
            
            PreparedStatement pst = conn.prepareStatement(createTableQuery);
            pst.executeUpdate();
            
            System.out.println("Tabel transaksi_log berhasil dibuat/sudah ada");
            
        } catch(Exception e) {
            System.err.println("Error creating transaction table: " + e.getMessage());
        }
    }
    
    // Method untuk menyimpan transaksi (dipanggil dari kasir.java)
    public static void simpanTransaksi(String kasir, int totalHarga, int totalBarang, String itemsDetail) {
        try {
            String url = "jdbc:mysql://localhost:3306/kasir";
            String user = "root";
            String pass = "";
            Connection conn = DriverManager.getConnection(url, user, pass);
            
            String query = "INSERT INTO transaksi_log (kasir, total_harga, total_barang, items_detail) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, kasir);
            pst.setInt(2, totalHarga);
            pst.setInt(3, totalBarang);
            pst.setString(4, itemsDetail);
            
            pst.executeUpdate();
            conn.close();
            
            System.out.println("Transaksi berhasil disimpan ke log");
            
        } catch(Exception e) {
            System.err.println("Error saving transaction: " + e.getMessage());
        }
    }
    
    private void loadRiwayatTransaksi() {
        try {
            String query;
            PreparedStatement pst;
            
            // Load semua transaksi (simplified untuk demo)
            query = "SELECT * FROM transaksi_log ORDER BY tanggal DESC LIMIT 50";
            pst = conn.prepareStatement(query);
            
            ResultSet rs = pst.executeQuery();
            
            tableModel.setRowCount(0);
            
            while(rs.next()) {
                int idTransaksi = rs.getInt("id_transaksi");
                int totalBarang = rs.getInt("total_barang");
                int totalHarga = rs.getInt("total_harga");
                String formattedHarga = "Rp " + String.format("%,d", totalHarga);
                
                Object[] row = {idTransaksi, totalBarang, formattedHarga};
                tableModel.addRow(row);
            }
            
        } catch(Exception e) {
            // Jika tabel belum ada atau error, tampilkan data dummy
            System.err.println("Error loading transaction history: " + e.getMessage());
            loadDummyData();
        }
    }
    
    private void loadDummyData() {
        // Tampilkan data dummy jika belum ada transaksi
        tableModel.setRowCount(0);
        
        Object[][] dummyData = {
            {"001", "5", "Rp 150,000"},
            {"002", "3", "Rp 75,000"},
            {"003", "8", "Rp 250,000"},
            {"004", "2", "Rp 50,000"}
        };
        
        for(Object[] row : dummyData) {
            tableModel.addRow(row);
        }
    }
    
    private void showTransactionDetail() {
        int selectedRow = TabelRiwayat.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dilihat detailnya!");
            return;
        }
        
        String idPenjualan = tableModel.getValueAt(selectedRow, 0).toString();
        String jumlahBarang = tableModel.getValueAt(selectedRow, 1).toString();
        String totalPembelian = tableModel.getValueAt(selectedRow, 2).toString();
        
        try {
            // Ambil detail dari database
            String query = "SELECT * FROM transaksi_log WHERE id_transaksi = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, idPenjualan);
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                Timestamp timestamp = rs.getTimestamp("tanggal");
                String tanggal = dateFormat.format(new Date(timestamp.getTime()));
                String kasir = rs.getString("kasir");
                String items = rs.getString("items_detail");
                String status = rs.getString("status");
                
                String detail = "=== DETAIL TRANSAKSI ===\n\n" +
                               "ID Penjualan: " + idPenjualan + "\n" +
                               "Tanggal: " + tanggal + "\n" +
                               "Kasir: " + kasir + "\n" +
                               "Jumlah Barang: " + jumlahBarang + "\n" +
                               "Total Pembelian: " + totalPembelian + "\n" +
                               "Status: " + status + "\n\n" +
                               "Detail Items:\n" + items;
                
                JOptionPane.showMessageDialog(this, detail, "Detail Transaksi", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch(Exception e) {
            // Fallback jika tidak ada detail di database
            String detail = "=== DETAIL TRANSAKSI ===\n\n" +
                           "ID Penjualan: " + idPenjualan + "\n" +
                           "Jumlah Barang: " + jumlahBarang + "\n" +
                           "Total Pembelian: " + totalPembelian + "\n\n" +
                           "Detail lengkap akan tersedia setelah transaksi baru dibuat.";
            
            JOptionPane.showMessageDialog(this, detail, "Detail Transaksi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelRiwayat = new javax.swing.JTable();
        jMenuBar2 = new javax.swing.JMenuBar();
        MenuDropdown = new javax.swing.JMenu();
        Jkasir = new javax.swing.JMenuItem();
        JRiwayat = new javax.swing.JMenuItem();
        JProfil = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("RIWAYAT");

        TabelRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID_PENJUALAN", "JUMLAH_BARANG", "TOTAL PEMBELIAN"
            }
        ));
        jScrollPane1.setViewportView(TabelRiwayat);

        MenuDropdown.setText("MENU");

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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(41, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 435, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(174, 174, 174)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 197, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(31, 31, 31))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(29, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 374, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void JkasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JkasirActionPerformed
        if(UserSession.canAccessKasir()) {
            new kasir().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk mengakses kasir.");
        }
    }//GEN-LAST:event_JkasirActionPerformed

    private void JRiwayatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JRiwayatActionPerformed
         JOptionPane.showMessageDialog(this, "Anda sudah berada di halaman riwayat.");
    }//GEN-LAST:event_JRiwayatActionPerformed

    private void JProfilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JProfilActionPerformed
    new profil().setVisible(true);  // Tampilkan halaman profil
    this.dispose();  // Tutup halaman saat ini (misalnya riwayat atau halaman lain)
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
            java.util.logging.Logger.getLogger(riwayat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(riwayat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(riwayat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(riwayat.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new riwayat().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem JProfil;
    private javax.swing.JMenuItem JRiwayat;
    private javax.swing.JMenuItem Jkasir;
    private javax.swing.JMenu MenuDropdown;
    private javax.swing.JTable TabelRiwayat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
