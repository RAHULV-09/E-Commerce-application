import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminPage extends JFrame implements ActionListener {
    Connection con;
    JTable productTable;
    DefaultTableModel model;
    JTextField txtCatId, txtProdName, txtDesc, txtPrice, txtQty;
    JButton addButton, deleteButton;

    public AdminPage(Connection con) {
        this.con = con;
        setTitle("Admin Page - Manage Products");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table for displaying products
        model = new DefaultTableModel(new String[]{"Product ID", "Category ID", "Name", "Description", "Price", "Stock"}, 0);
        productTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        // Panel for add product form
        JPanel formPanel = new JPanel(new GridLayout(2, 6, 10, 10));
        txtCatId = new JTextField();
        txtProdName = new JTextField();
        txtDesc = new JTextField();
        txtPrice = new JTextField();
        txtQty = new JTextField();
        addButton = new JButton("Add Product");
        deleteButton = new JButton("Delete Selected");

        formPanel.add(new JLabel("Category ID"));
        formPanel.add(new JLabel("Name"));
        formPanel.add(new JLabel("Description"));
        formPanel.add(new JLabel("Price"));
        formPanel.add(new JLabel("Stock Qty"));
        formPanel.add(new JLabel("")); // placeholder

        formPanel.add(txtCatId);
        formPanel.add(txtProdName);
        formPanel.add(txtDesc);
        formPanel.add(txtPrice);
        formPanel.add(txtQty);
        formPanel.add(addButton);

        add(formPanel, BorderLayout.NORTH);

        // Panel for delete button
        JPanel deletePanel = new JPanel();
        deletePanel.add(deleteButton);
        add(deletePanel, BorderLayout.SOUTH);

        addButton.addActionListener(this);
        deleteButton.addActionListener(this);

        loadProducts(); // load products from DB initially

        setVisible(true);
    }

    private void loadProducts() {
        try {
            model.setRowCount(0); // clear table
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT prod_id, cat_id, prod_name, description, price, stock_qty FROM new_products");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("prod_id"),
                        rs.getInt("cat_id"),
                        rs.getString("prod_name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("stock_qty")
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addProduct();
        } else if (e.getSource() == deleteButton) {
            deleteProduct();
        }
    }

    private void addProduct() {
        try {
            int catId = Integer.parseInt(txtCatId.getText());
            String name = txtProdName.getText();
            String desc = txtDesc.getText();
            double price = Double.parseDouble(txtPrice.getText());
            int qty = Integer.parseInt(txtQty.getText());

            String query = "INSERT INTO new_products (cat_id, prod_name, description, price, stock_qty) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, catId);
            pst.setString(2, name);
            pst.setString(3, desc);
            pst.setDouble(4, price);
            pst.setInt(5, qty);

            pst.executeUpdate();
            pst.close();

            JOptionPane.showMessageDialog(this, "Product added successfully!");
            loadProducts(); // refresh table
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.");
            return;
        }

        int prodId = (int) model.getValueAt(selectedRow, 0);

        try {
            String query = "DELETE FROM new_products WHERE prod_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, prodId);
            pst.executeUpdate();
            pst.close();

            JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            loadProducts(); // refresh table
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting product: " + ex.getMessage());
        }
    }
}
