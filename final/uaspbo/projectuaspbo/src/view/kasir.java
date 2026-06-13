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
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public class kasir extends javax.swing.JFrame {
    
    private Connection conn;
    private DefaultTableModel tableModel;
    private int totalHarga = 0;
    private NumberFormat currencyFormat;
    
    // Class untuk item keranjang
    private class KeranjangItem {
        int idProduk;
        String namaProduk;
        int harga;
        int jumlah;
        int subtotal;
        
        KeranjangItem(int idProduk, String namaProduk, int harga, int jumlah) {
            this.idProduk = idProduk;
            this.namaProduk = namaProduk;
            this.harga = harga;
            this.jumlah = jumlah;
            this.subtotal = harga * jumlah;
        }
    }
    
    private List<KeranjangItem> keranjang = new ArrayList<>();

    public kasir() {
        // Cek authorization
        if(!UserSession.canAccessKasir()) {
            JOptionPane.showMessageDialog(this, "Akses ditolak! Anda tidak memiliki izin untuk mengakses kasir.");
            redirectToAuthorizedPage();
            return;
        }
        
        initComponents();
        setupDatabase();
        setupTable();
        setupCurrency();
        loadProdukToComboBox();
        updateTotal();
        
        // Set title dengan info user
        this.setTitle("Kasir - " + UserSession.getUsername() + " (" + UserSession.getRole().toUpperCase() + ")");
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
        String[] columnNames = {"ID", "Nama Produk", "Harga", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        TabelKasir.setModel(tableModel);
    }
    
    private void setupCurrency() {
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    }
    
    private void loadProdukToComboBox() {
        try {
            CBarang.removeAllItems();
            CBarang.addItem("-- Pilih Produk --");
            
            // Coba beberapa kemungkinan nama kolom
            String query = "SELECT nama_produk FROM produk ORDER BY nama_produk";
            PreparedStatement pst = conn.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while(rs.next()) {
                CBarang.addItem(rs.getString("nama_produk"));
            }
            
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }
    }
    
    private void cekStock() {
        String selectedProduct = (String) CBarang.getSelectedItem();
        
        if(selectedProduct == null || selectedProduct.equals("-- Pilih Produk --")) {
            jLabel7.setText("0");
            return;
        }
        
        try {
            // Cek struktur tabel dulu
            String describeQuery = "DESCRIBE produk";
            PreparedStatement pstDescribe = conn.prepareStatement(describeQuery);
            ResultSet rsDescribe = pstDescribe.executeQuery();
            
            String stockColumn = "stock"; // default
            
            // Cek apakah ada kolom stock/stok
            while(rsDescribe.next()) {
                String columnName = rsDescribe.getString("Field");
                if(columnName.equalsIgnoreCase("stok") || columnName.equalsIgnoreCase("stock")) {
                    stockColumn = columnName;
                    break;
                }
            }
            
            // Query stock dengan nama kolom yang benar
            String query = "SELECT " + stockColumn + " FROM produk WHERE nama_produk = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, selectedProduct);
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                jLabel7.setText(String.valueOf(rs.getInt(stockColumn)));
            } else {
                jLabel7.setText("0");
            }
            
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error checking stock: " + e.getMessage());
            jLabel7.setText("0");
        }
    }
    
    private void tambahKeKeranjang() {
        String selectedProduct = (String) CBarang.getSelectedItem();
        String jumlahText = TJumlah.getText().trim();
        
        if(selectedProduct == null || selectedProduct.equals("-- Pilih Produk --")) {
            JOptionPane.showMessageDialog(this, "Pilih produk terlebih dahulu!");
            return;
        }
        
        if(jumlahText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah barang!");
            return;
        }
        
        try {
            int jumlahBeli = Integer.parseInt(jumlahText);
            int stockTersedia = Integer.parseInt(jLabel7.getText());
            
            if(jumlahBeli <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!");
                return;
            }
            
            if(jumlahBeli > stockTersedia) {
                JOptionPane.showMessageDialog(this, "Stock tidak mencukupi! Stock tersedia: " + stockTersedia);
                return;
            }
            
            // Get product details - flexible column names
            String query = "SELECT * FROM produk WHERE nama_produk = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, selectedProduct);
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                // Get column values dynamically
                int idProduk = 0;
                String namaProduk = "";
                int harga = 0;
                
                try {
                    idProduk = rs.getInt("id_produk");
                } catch(Exception e) {
                    try {
                        idProduk = rs.getInt("id");
                    } catch(Exception ex) {
                        idProduk = rs.getInt(1); // first column
                    }
                }
                
                try {
                    namaProduk = rs.getString("nama_produk");
                } catch(Exception e) {
                    try {
                        namaProduk = rs.getString("nama");
                    } catch(Exception ex) {
                        namaProduk = selectedProduct;
                    }
                }
                
                try {
                    harga = rs.getInt("harga");
                } catch(Exception e) {
                    try {
                        harga = rs.getInt("price");
                    } catch(Exception ex) {
                        harga = 0;
                    }
                }
                
                // Check if item already in cart
                boolean found = false;
                for(KeranjangItem item : keranjang) {
                    if(item.idProduk == idProduk) {
                        // Update quantity
                        int newJumlah = item.jumlah + jumlahBeli;
                        if(newJumlah > stockTersedia) {
                            JOptionPane.showMessageDialog(this, "Total jumlah melebihi stock!");
                            return;
                        }
                        item.jumlah = newJumlah;
                        item.subtotal = item.harga * item.jumlah;
                        found = true;
                        break;
                    }
                }
                
                if(!found) {
                    keranjang.add(new KeranjangItem(idProduk, namaProduk, harga, jumlahBeli));
                }
                
                updateTableKeranjang();
                updateTotal();
                clearForm();
                JOptionPane.showMessageDialog(this, "Produk berhasil ditambahkan ke keranjang!");
            }
            
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!");
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void updateTableKeranjang() {
        tableModel.setRowCount(0);
        
        for(KeranjangItem item : keranjang) {
            Object[] row = {
                item.idProduk,
                item.namaProduk,
                "Rp " + String.format("%,d", item.harga),
                item.jumlah,
                "Rp " + String.format("%,d", item.subtotal)
            };
            tableModel.addRow(row);
        }
    }
    
    private void updateTotal() {
        totalHarga = 0;
        for(KeranjangItem item : keranjang) {
            totalHarga += item.subtotal;
        }
        jLabel3.setText("Rp " + String.format("%,d", totalHarga));
    }
    
    private void editKeranjang() {
        int selectedRow = TabelKasir.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin diedit!");
            return;
        }
        
        KeranjangItem item = keranjang.get(selectedRow);
        
        String input = JOptionPane.showInputDialog(this, 
            "Edit jumlah untuk " + item.namaProduk + ":", 
            item.jumlah);
            
        if(input != null && !input.trim().isEmpty()) {
            try {
                int newJumlah = Integer.parseInt(input.trim());
                
                if(newJumlah <= 0) {
                    JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!");
                    return;
                }
                
                // Check stock
                String query = "SELECT stock FROM produk WHERE id_produk = ?";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setInt(1, item.idProduk);
                ResultSet rs = pst.executeQuery();
                
                if(rs.next() && newJumlah <= rs.getInt("stock")) {
                    item.jumlah = newJumlah;
                    item.subtotal = item.harga * item.jumlah;
                    updateTableKeranjang();
                    updateTotal();
                    JOptionPane.showMessageDialog(this, "Jumlah berhasil diupdate!");
                } else {
                    JOptionPane.showMessageDialog(this, "Stock tidak mencukupi!");
                }
                
            } catch(NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!");
            } catch(Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void deleteFromKeranjang() {
        int selectedRow = TabelKasir.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus item ini dari keranjang?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION);
            
        if(confirm == JOptionPane.YES_OPTION) {
            keranjang.remove(selectedRow);
            updateTableKeranjang();
            updateTotal();
            JOptionPane.showMessageDialog(this, "Item berhasil dihapus!");
        }
    }
    
    private void bayar() {
        if(keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang kosong! Tambahkan produk terlebih dahulu.");
            return;
        }
        
        String input = JOptionPane.showInputDialog(this,
            "Total: Rp " + String.format("%,d", totalHarga) + "\n\nMasukkan jumlah uang:",
            "Pembayaran");
            
        if(input != null && !input.trim().isEmpty()) {
            try {
                int uangBayar = Integer.parseInt(input.trim());
                
                if(uangBayar < totalHarga) {
                    JOptionPane.showMessageDialog(this, "Uang tidak mencukupi!");
                    return;
                }
                
                int kembalian = uangBayar - totalHarga;
                
                // Process transaction
                if(prosesTransaksi()) {
                    // Simpan ke riwayat transaksi
                    String itemsDetail = buildItemsDetail();
                    int totalBarang = getTotalBarang();
                    riwayat.simpanTransaksi(UserSession.getUsername(), totalHarga, totalBarang, itemsDetail);
                    
                    String message = "PEMBAYARAN BERHASIL!\n\n" +
                                   "Total: Rp " + String.format("%,d", totalHarga) + "\n" +
                                   "Bayar: Rp " + String.format("%,d", uangBayar) + "\n" +
                                   "Kembalian: Rp " + String.format("%,d", kembalian);
                    
                    JOptionPane.showMessageDialog(this, message);
                    
                    // Reset
                    resetKeranjang();
                } else {
                    JOptionPane.showMessageDialog(this, "Transaksi gagal!");
                }
                
            } catch(NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Masukkan jumlah uang yang valid!");
            }
        }
    }
    
    private boolean prosesTransaksi() {
        try {
            conn.setAutoCommit(false);
            
            // Debug: Print semua kolom yang ada di tabel produk
            String describeQuery = "DESCRIBE produk";
            PreparedStatement pstDescribe = conn.prepareStatement(describeQuery);
            ResultSet rsDescribe = pstDescribe.executeQuery();
            
            System.out.println("=== STRUKTUR TABEL PRODUK ===");
            String stockColumn = null;
            String idColumn = null;
            
            while(rsDescribe.next()) {
                String columnName = rsDescribe.getString("Field");
                String columnType = rsDescribe.getString("Type");
                System.out.println("Column: " + columnName + " | Type: " + columnType);
                
                // Detect stock column (bisa stock, stok, jumlah, qty, dll)
                if(columnName.toLowerCase().contains("stock") || 
                   columnName.toLowerCase().contains("stok") ||
                   columnName.toLowerCase().contains("qty") ||
                   columnName.toLowerCase().equals("jumlah")) {
                    stockColumn = columnName;
                }
                
                // Detect ID column (bisa id, id_produk, id_barang, dll)
                if(columnName.toLowerCase().contains("id") && 
                   (columnName.toLowerCase().contains("produk") || 
                    columnName.toLowerCase().contains("barang") ||
                    columnName.toLowerCase().equals("id"))) {
                    idColumn = columnName;
                }
            }
            
            System.out.println("Detected stock column: " + stockColumn);
            System.out.println("Detected ID column: " + idColumn);
            
            // Jika tidak ketemu kolom stock, coba nama-nama umum
            if(stockColumn == null) {
                String[] possibleStockColumns = {"stok", "stock", "jumlah", "qty", "quantity"};
                for(String col : possibleStockColumns) {
                    try {
                        String testQuery = "SELECT " + col + " FROM produk LIMIT 1";
                        PreparedStatement pstTest = conn.prepareStatement(testQuery);
                        pstTest.executeQuery();
                        stockColumn = col;
                        System.out.println("Found stock column by testing: " + stockColumn);
                        break;
                    } catch(Exception e) {
                        // Column doesn't exist, try next
                    }
                }
            }
            
            // Jika tidak ketemu kolom ID, coba nama-nama umum
            if(idColumn == null) {
                String[] possibleIdColumns = {"id", "id_produk", "id_barang", "kode", "kode_produk"};
                for(String col : possibleIdColumns) {
                    try {
                        String testQuery = "SELECT " + col + " FROM produk LIMIT 1";
                        PreparedStatement pstTest = conn.prepareStatement(testQuery);
                        pstTest.executeQuery();
                        idColumn = col;
                        System.out.println("Found ID column by testing: " + idColumn);
                        break;
                    } catch(Exception e) {
                        // Column doesn't exist, try next
                    }
                }
            }
            
            if(stockColumn == null || idColumn == null) {
                throw new SQLException("Tidak dapat menemukan kolom stock atau ID di tabel produk. " +
                                     "Stock column: " + stockColumn + ", ID column: " + idColumn);
            }
            
            // Update stock untuk setiap item di keranjang
            for(KeranjangItem item : keranjang) {
                // Cek stock terkini dulu
                String checkStockQuery = "SELECT " + stockColumn + " FROM produk WHERE " + idColumn + " = ?";
                PreparedStatement pstCheck = conn.prepareStatement(checkStockQuery);
                pstCheck.setInt(1, item.idProduk);
                ResultSet rsCheck = pstCheck.executeQuery();
                
                if(rsCheck.next()) {
                    int currentStock = rsCheck.getInt(stockColumn);
                    System.out.println("Current stock for " + item.namaProduk + ": " + currentStock);
                    
                    if(currentStock < item.jumlah) {
                        throw new SQLException("Stock tidak mencukupi untuk " + item.namaProduk + 
                                            ". Stock saat ini: " + currentStock + ", dibutuhkan: " + item.jumlah);
                    }
                } else {
                    throw new SQLException("Produk " + item.namaProduk + " tidak ditemukan dengan ID: " + item.idProduk);
                }
                
                // Update stock
                String queryUpdateStock = "UPDATE produk SET " + stockColumn + " = " + stockColumn + " - ? WHERE " + idColumn + " = ?";
                System.out.println("Update query: " + queryUpdateStock);
                
                PreparedStatement pstUpdateStock = conn.prepareStatement(queryUpdateStock);
                pstUpdateStock.setInt(1, item.jumlah);
                pstUpdateStock.setInt(2, item.idProduk);
                
                int rowsAffected = pstUpdateStock.executeUpdate();
                if(rowsAffected == 0) {
                    throw new SQLException("Gagal update stock untuk produk: " + item.namaProduk + " (ID: " + item.idProduk + ")");
                }
                
                System.out.println("Successfully updated stock for " + item.namaProduk + ": -" + item.jumlah);
            }
            
            conn.commit();
            conn.setAutoCommit(true);
            
            System.out.println("=== TRANSACTION COMPLETED SUCCESSFULLY ===");
            return true;
            
        } catch(Exception e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch(Exception ex) {
                ex.printStackTrace();
            }
            
            // Log error detail
            System.err.println("=== TRANSACTION FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(this, 
                "Error processing transaction:\n" + e.getMessage() + 
                "\n\nCek console output untuk detail struktur database.", 
                "Transaction Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void resetKeranjang() {
        keranjang.clear();
        updateTableKeranjang();
        updateTotal();
        clearForm();
        loadProdukToComboBox();
    }
    
    private int getTotalBarang() {
        int total = 0;
        for(KeranjangItem item : keranjang) {
            total += item.jumlah;
        }
        return total;
    }
    
    private String buildItemsDetail() {
        StringBuilder items = new StringBuilder();
        for(int i = 0; i < keranjang.size(); i++) {
            KeranjangItem item = keranjang.get(i);
            items.append(item.namaProduk)
                 .append(" (")
                 .append(item.jumlah)
                 .append("x) = Rp ")
                 .append(String.format("%,d", item.subtotal));
            
            if(i < keranjang.size() - 1) {
                items.append(", ");
            }
        }
        return items.toString();
    }
    
    private void clearForm() {
        CBarang.setSelectedIndex(0);
        TJumlah.setText("");
        jLabel7.setText("0");
    }
    
    private void redirectToAuthorizedPage() {
        if(UserSession.isAdmin()) {
            // new kelola_stock().setVisible(true); // Commented karena kelola_stock error
            new profil().setVisible(true); // Redirect ke profil dulu
        } else {
            new login().setVisible(true);
        }
        this.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TabelKasir = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        TJumlah = new javax.swing.JTextField();
        BTambah = new javax.swing.JButton();
        CBarang = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        BEdit = new javax.swing.JButton();
        BDelete = new javax.swing.JButton();
        BUpdate = new javax.swing.JButton();
        BBayar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jMenuBar2 = new javax.swing.JMenuBar();
        MenuDropdown = new javax.swing.JMenu();
        Jkasir = new javax.swing.JMenuItem();
        JRiwayat = new javax.swing.JMenuItem();
        JProfil = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("KASIR");

        TabelKasir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID_BARANG", "NAMA_BARANG", "JUMLAH_BARANG", "HARGA"
            }
        ));
        jScrollPane2.setViewportView(TabelKasir);

        jLabel4.setText("NAMA_BARANG");

        jLabel5.setText("JUMLAH");

        BTambah.setText("TAMBAH");
        BTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BTambahActionPerformed(evt);
            }
        });

        CBarang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "BERAS 25KG", "Item 2", "Item 3", "Item 4" }));
        CBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBarangActionPerformed(evt);
            }
        });

        jLabel6.setText("CEK STOCK");

        jLabel7.setText("11");

        BEdit.setText("EDIT");
        BEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BEditActionPerformed(evt);
            }
        });

        BDelete.setText("DELETE");
        BDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BDeleteActionPerformed(evt);
            }
        });

        BUpdate.setText("UPDATE");
        BUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BUpdateActionPerformed(evt);
            }
        });

        BBayar.setText("BAYAR");
        BBayar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BBayarActionPerformed(evt);
            }
        });

        jLabel2.setText("TOTAL");

        jLabel3.setText("Rp.XXXXX");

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
            .addGroup(layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(184, 184, 184)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel4)
                                            .addComponent(jLabel5)
                                            .addComponent(jLabel6))
                                        .addGap(46, 46, 46)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addGap(6, 6, 6)
                                                .addComponent(jLabel7))
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(TJumlah)
                                                .addComponent(CBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(BTambah)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(BEdit)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(BUpdate)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(BDelete)))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(4, 4, 4)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(BBayar)
                        .addGap(33, 33, 33)))
                .addContainerGap(68, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(jLabel1)
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(CBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7))
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(TJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BTambah)
                    .addComponent(BEdit)
                    .addComponent(BDelete)
                    .addComponent(BUpdate))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BBayar)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addContainerGap(83, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTambahActionPerformed
        tambahKeKeranjang();
    }//GEN-LAST:event_BTambahActionPerformed

    private void BEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BEditActionPerformed
         editKeranjang();
    }//GEN-LAST:event_BEditActionPerformed

    private void BDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BDeleteActionPerformed
        deleteFromKeranjang();
    }//GEN-LAST:event_BDeleteActionPerformed

    private void BUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BUpdateActionPerformed
        editKeranjang();
    }//GEN-LAST:event_BUpdateActionPerformed

    private void BBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BBayarActionPerformed
        bayar();
    }//GEN-LAST:event_BBayarActionPerformed

    private void CBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBarangActionPerformed
        cekStock();
    }//GEN-LAST:event_CBarangActionPerformed

    private void JkasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JkasirActionPerformed
         JOptionPane.showMessageDialog(this, "Anda sudah berada di halaman kasir.");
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
            java.util.logging.Logger.getLogger(kasir.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(kasir.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(kasir.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(kasir.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new kasir().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BBayar;
    private javax.swing.JButton BDelete;
    private javax.swing.JButton BEdit;
    private javax.swing.JButton BTambah;
    private javax.swing.JButton BUpdate;
    private javax.swing.JComboBox<String> CBarang;
    private javax.swing.JMenuItem JProfil;
    private javax.swing.JMenuItem JRiwayat;
    private javax.swing.JMenuItem Jkasir;
    private javax.swing.JMenu MenuDropdown;
    private javax.swing.JTextField TJumlah;
    private javax.swing.JTable TabelKasir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
