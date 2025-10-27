import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CheckoutPage extends JFrame {
    Connection con;
    DefaultListModel<String> cartListModel = new DefaultListModel<>();
    JList<String> cartList;
    JButton backButton, removeButton;
    int userId;

    public CheckoutPage(int userId, Connection con) {
        this.userId = userId;
        this.con = con;

        setTitle("Checkout");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLayout(new BorderLayout());

        cartList = new JList<>(cartListModel);
        add(new JScrollPane(cartList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        backButton = new JButton("Back to Catalog");
        removeButton = new JButton("Remove Selected Item");
        buttonPanel.add(removeButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            dispose();
            new CatalogPage(userId, con);
        });

        removeButton.addActionListener(e -> removeSelectedItem());

        loadCart();
        setVisible(true);
    }

    private void loadCart() {
        try {
            String query = "SELECT c.cart_item_id, p.prod_name, p.price, c.quantity " +
                           "FROM new_cart_items c " +
                           "JOIN new_cart cart ON c.cart_id = cart.cart_id " +
                           "JOIN new_products p ON c.prod_id = p.prod_id " +
                           "WHERE cart.user_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            cartListModel.clear();
            double total = 0;
            while (rs.next()) {
                int cartItemId = rs.getInt("cart_item_id");
                String name = rs.getString("prod_name");
                double price = rs.getDouble("price");
                int qty = rs.getInt("quantity");
                total += price * qty;
              
                cartListModel.addElement(cartItemId + ": " + name + " - $" + price + " x " + qty);
            }
            cartListModel.addElement("Total: $" + total);
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeSelectedItem() {
        String selected = cartList.getSelectedValue();
        if (selected == null || selected.startsWith("Total:")) {
            JOptionPane.showMessageDialog(this, "Select an item to remove!");
            return;
        }

        try {
            int cartItemId = Integer.parseInt(selected.split(":")[0]);
            String deleteQuery = "DELETE FROM new_cart_items WHERE cart_item_id = ?";
            PreparedStatement pst = con.prepareStatement(deleteQuery);
            pst.setInt(1, cartItemId);
            pst.executeUpdate();
            pst.close();

            JOptionPane.showMessageDialog(this, "Item removed from cart.");
            loadCart(); // Refresh cart display
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
