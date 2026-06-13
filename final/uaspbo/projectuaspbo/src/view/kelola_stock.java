/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import sesi.UserSession;
import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class kelola_stock extends javax.swing.JFrame {
    
    private Connection conn;
    private DefaultTableModel tableModel;

    public kelola_stock() {
        // Check authorization - hanya admin yang bisa kelola stock
        if(!UserSession.canAccessStock()) {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk mengelola stock.");
            redirectToAuthorizedPage();
            return;
        }
        
        initComponents();
        setupDatabase();
        setupTable();
        setupEventHandlers();
        setupMenuActions();
        loadStockData();
        
        // Set title dengan info user
        this.setTitle("Kelola Stock - " + UserSession.getUsername() + " (" + UserSession.getRole().toUpperCase() + ")");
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
        String[] columnNames = {"ID Produk", "Nama Produk", "Harga", "Stock"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TabelStock.setModel(tableModel);
        
        // Set column widths
        TabelStock.getColumnModel().getColumn(0).setPreferredWidth(80);
        TabelStock.getColumnModel().getColumn(1).setPreferredWidth(200);
        TabelStock.getColumnModel().getColumn(2).setPreferredWidth(100);
        TabelStock.getColumnModel().getColumn(3).setPreferredWidth(80);
    }
    
    private void setupEventHandlers() {
        // Button event handlers
        BTambah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambahProduk();
            }
        });
        
        BEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editFromTable();
            }
        });
        
        BUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateProduk();
            }
        });
        
        BDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteProduk();
            }
        });
        
        // Table click handler
        TabelStock.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                editFromTable();
            }
        });
    }
    
    private void setupMenuActions() {
        // Menu item actions
        jMenuItem3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Sudah di kelola stock
                JOptionPane.showMessageDialog(kelola_stock.this, "Anda sudah berada di halaman Kelola Stock.");
            }
        });
        
        jMenuItem4.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(UserSession.canAccessKasir()) {
                    new kasir().setVisible(true);
                    kelola_stock.this.dispose();
                } else {
                    JOptionPane.showMessageDialog(kelola_stock.this, "Akses ditolak! Anda tidak memiliki izin untuk mengakses kasir.");
                }
            }
        });
        
        jMenuItem1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(UserSession.canAccessRiwayat()) {
                    new riwayat().setVisible(true);
                    kelola_stock.this.dispose();
                } else {
                    JOptionPane.showMessageDialog(kelola_stock.this, "Akses ditolak! Anda tidak memiliki izin untuk melihat riwayat.");
                }
            }
        });
        
        jMenuItem2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new profil().setVisible(true);
                kelola_stock.this.dispose();
            }
        });
    }
    
    private void loadStockData() {
        try {
            // Tambahkan kolom harga ke query dan table
            String query = "SELECT id_produk, nama_produk, harga, stok FROM produk ORDER BY id_produk";
            PreparedStatement pst = conn.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            tableModel.setRowCount(0);
            
            while(rs.next()) {
                Object[] row = {
                    rs.getInt("id_produk"),
                    rs.getString("nama_produk"),
                    "Rp " + String.format("%,d", rs.getInt("harga")),
                    rs.getInt("stok")
                };
                tableModel.addRow(row);
            }
            
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading stock data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void clearForm() {
        TID.setText("");
        TBarang.setText("");
        TJumlah.setText("");
    }
    
    private void redirectToAuthorizedPage() {
        if(UserSession.isKasir()) {
            new kasir().setVisible(true);
        } else if(UserSession.isAdmin()) {
            new profil().setVisible(true);
        } else {
            new login().setVisible(true);
        }
        this.dispose();
    }
    
    private void tambahProduk() {
        String namaProduk = TBarang.getText().trim();
        String stockText = TJumlah.getText().trim();
        
        if(namaProduk.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama produk dan jumlah stock harus diisi!");
            return;
        }
        
        // Minta input harga
        String hargaInput = JOptionPane.showInputDialog(this, "Masukkan harga produk:");
        if(hargaInput == null || hargaInput.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harga harus diisi!");
            return;
        }
        
        try {
            int harga = Integer.parseInt(hargaInput.trim());
            int stock = Integer.parseInt(stockText);
            
            if(harga <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Harga harus lebih dari 0 dan stock tidak boleh negatif!");
                return;
            }
            
            String query = "INSERT INTO produk (nama_produk, harga, stok) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, namaProduk);
            pst.setInt(2, harga);
            pst.setInt(3, stock);
            
            int result = pst.executeUpdate();
            
            if(result > 0) {
                JOptionPane.showMessageDialog(this, "Produk berhasil ditambahkan!");
                clearForm();
                loadStockData();
            }
            
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan stock harus berupa angka!");
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void updateProduk() {
        String idText = TID.getText().trim();
        String namaProduk = TBarang.getText().trim();
        String stockText = TJumlah.getText().trim();
        
        if(idText.isEmpty() || namaProduk.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi! Pilih data dari tabel terlebih dahulu.");
            return;
        }
        
        // Minta input harga baru
        String hargaInput = JOptionPane.showInputDialog(this, "Masukkan harga baru:", getCurrentHarga(idText));
        if(hargaInput == null || hargaInput.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harga harus diisi!");
            return;
        }
        
        try {
            int idProduk = Integer.parseInt(idText);
            int harga = Integer.parseInt(hargaInput.trim());
            int stock = Integer.parseInt(stockText);
            
            if(harga <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Harga harus lebih dari 0 dan stock tidak boleh negatif!");
                return;
            }
            
            String query = "UPDATE produk SET nama_produk=?, harga=?, stok=? WHERE id_produk=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, namaProduk);
            pst.setInt(2, harga);
            pst.setInt(3, stock);
            pst.setInt(4, idProduk);
            
            int result = pst.executeUpdate();
            
            if(result > 0) {
                JOptionPane.showMessageDialog(this, "Produk berhasil diupdate!");
                clearForm();
                loadStockData();
            }
            
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID, harga dan stock harus berupa angka!");
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private String getCurrentHarga(String idProduk) {
        try {
            String query = "SELECT harga FROM produk WHERE id_produk = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, Integer.parseInt(idProduk));
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                return String.valueOf(rs.getInt("harga"));
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return "";
    }
    
    private void deleteProduk() {
        String idText = TID.getText().trim();
        
        if(idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang ingin dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus produk ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION);
            
        if(confirm == JOptionPane.YES_OPTION) {
            try {
                int idProduk = Integer.parseInt(idText);
                
                String query = "DELETE FROM produk WHERE id_produk=?";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setInt(1, idProduk);
                
                int result = pst.executeUpdate();
                
                if(result > 0) {
                    JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                    clearForm();
                    loadStockData();
                } else {
                    JOptionPane.showMessageDialog(this, "Produk tidak ditemukan!");
                }
                
            } catch(NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID produk tidak valid!");
            } catch(Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void editFromTable() {
        int selectedRow = TabelStock.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang ingin diedit!");
            return;
        }
        
        // Fill form dengan data dari row yang dipilih
        int idProduk = (Integer) tableModel.getValueAt(selectedRow, 0);
        String namaProduk = (String) tableModel.getValueAt(selectedRow, 1);
        int stock = (Integer) tableModel.getValueAt(selectedRow, 3);
        
        TID.setText(String.valueOf(idProduk));
        TBarang.setText(namaProduk);
        TJumlah.setText(String.valueOf(stock));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelStock = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        TID = new javax.swing.JTextField();
        TBarang = new javax.swing.JTextField();
        TJumlah = new javax.swing.JTextField();
        BTambah = new javax.swing.JButton();
        BEdit = new javax.swing.JButton();
        BUpdate = new javax.swing.JButton();
        BDelete = new javax.swing.JButton();
        jMenuBar2 = new javax.swing.JMenuBar();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("KELOLA STOCK");

        TabelStock.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID_BARANG", "NAMA_BARANG", "JUMLAH_STOCK"
            }
        ));
        jScrollPane1.setViewportView(TabelStock);

        jLabel2.setText("ID_BARANG");

        jLabel3.setText("NAMA_BARANG");

        jLabel4.setText("JUMLAH_BARANG");

        BTambah.setText("TAMBAH");

        BEdit.setText("EDIT");

        BUpdate.setText("UPDATE");

        BDelete.setText("DELETE");

        jMenu4.setText("MENU");

        jMenuItem3.setText("KELOLA STOCK");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem3);

        jMenuItem4.setText("KASIR");
        jMenu4.add(jMenuItem4);

        jMenuItem1.setText("RIWAYAT");
        jMenu4.add(jMenuItem1);

        jMenuItem2.setText("PROFIL");
        jMenu4.add(jMenuItem2);

        jMenuBar2.add(jMenu4);

        setJMenuBar(jMenuBar2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(56, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(162, 162, 162)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(66, 66, 66)
                        .addComponent(TID, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addGap(33, 33, 33)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(TBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(TJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(79, 79, 79)
                        .addComponent(BTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BUpdate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BDelete)
                        .addGap(46, 46, 46)))
                .addGap(42, 42, 42))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(jLabel1)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(TID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(TBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BTambah)
                    .addComponent(BEdit)
                    .addComponent(BUpdate)
                    .addComponent(BDelete))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(148, 148, 148))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem3ActionPerformed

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
            java.util.logging.Logger.getLogger(kelola_stock.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kelola_stock.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kelola_stock.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kelola_stock.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kelola_stock().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BDelete;
    private javax.swing.JButton BEdit;
    private javax.swing.JButton BTambah;
    private javax.swing.JButton BUpdate;
    private javax.swing.JTextField TBarang;
    private javax.swing.JTextField TID;
    private javax.swing.JTextField TJumlah;
    private javax.swing.JTable TabelStock;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
