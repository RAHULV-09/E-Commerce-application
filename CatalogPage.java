import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CatalogPage extends JFrame {
    Connection con;
    DefaultListModel<String> productListModel = new DefaultListModel<>();
    JList<String> productList;
    JButton addToCartButton, checkoutButton;
    int userId;

    public CatalogPage(int userId, Connection con) {
        this.userId = userId;
        this.con = con;

        setTitle("Product Catalog");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLayout(new BorderLayout());

        productList = new JList<>(productListModel);
        JScrollPane scrollPane = new JScrollPane(productList);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        addToCartButton = new JButton("Add to Cart");
        checkoutButton = new JButton("Go to Checkout");
        buttonPanel.add(addToCartButton);
        buttonPanel.add(checkoutButton);
        add(buttonPanel, BorderLayout.SOUTH);

        addToCartButton.addActionListener(e -> {
            String selected = productList.getSelectedValue();
            if (selected != null) addToCart(selected);
            else JOptionPane.showMessageDialog(this, "Select a product first!");
        });

        checkoutButton.addActionListener(e -> {
            dispose(); // Close catalog
            new CheckoutPage(userId, con); // Open checkout
        });

        loadProducts();
        setVisible(true);
    }

    private void loadProducts() {
        try {
            String query = "SELECT prod_id, prod_name, price FROM new_products";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            productListModel.clear();
            while (rs.next()) {
                int id = rs.getInt("prod_id");
                String name = rs.getString("prod_name");
                double price = rs.getDouble("price");
                productListModel.addElement(id + ": " + name + " - $" + price);
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addToCart(String selectedProduct) {
        try {
            int productId = Integer.parseInt(selectedProduct.split(":")[0]);

            // Get or create cart
            String getCart = "SELECT cart_id FROM new_cart WHERE user_id = ?";
            PreparedStatement pst = con.prepareStatement(getCart);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            int cartId;
            if (rs.next()) {
                cartId = rs.getInt("cart_id");
            } else {
                String createCart = "INSERT INTO new_cart (user_id) VALUES (?)";
                PreparedStatement createPst = con.prepareStatement(createCart, Statement.RETURN_GENERATED_KEYS);
                createPst.setInt(1, userId);
                createPst.executeUpdate();
                ResultSet keys = createPst.getGeneratedKeys();
                keys.next();
                cartId = keys.getInt(1);
                createPst.close();
            }
            rs.close();
            pst.close();

            // Insert product
            String insertQuery = "INSERT INTO new_cart_items (cart_id, prod_id, quantity) VALUES (?, ?, 1)";
            PreparedStatement insertPst = con.prepareStatement(insertQuery);
            insertPst.setInt(1, cartId);
            insertPst.setInt(2, productId);
            insertPst.executeUpdate();
            insertPst.close();

            JOptionPane.showMessageDialog(this, "Product added to cart.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
