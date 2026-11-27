import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Online Shopping Cart Application
 * Demonstrates Java AWT, Swing, event handling, and layout managers.
 */
public class OnlineShoppingCartGUI extends JFrame {

    // ---------------------------------------------------------------- Model
    private static class Product {
        final String name, category;
        final double price;
        int stock;
        Product(String name, String category, double price, int stock) {
            this.name = name; this.category = category; this.price = price; this.stock = stock;
        }
    }

    private static class CartItem {
        final Product product;
        int quantity;
        CartItem(Product product, int quantity) { this.product = product; this.quantity = quantity; }
        double subtotal() { return product.price * quantity; }
    }

    private static final double GST_RATE = 0.18;
    private static final double FREE_DELIVERY_ABOVE = 1000.00;
    private static final double DELIVERY_CHARGE = 49.00;
    private static final String RUPEE = "\u20B9";

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> visibleProducts = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();
    private String appliedCoupon = null;
    private int ordersPlaced = 0;
    private int nextOrderNo = 1001;

    // ---------------------------------------------------------------- UI
    private JComboBox<String> categoryBox;
    private JTextField searchField;
    private JTable catalogTable;
    private DefaultTableModel catalogModel;
    private JSpinner quantitySpinner;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JTextField couponField;
    private JLabel itemsLabel, cartTotalLabel, ordersLabel;
    private JLabel subtotalValue, discountValue, gstValue, deliveryValue, totalValue;
    private JTextField nameField, addressField;
    private JComboBox<String> paymentBox;

    public OnlineShoppingCartGUI() {
        setTitle("Online Shopping Cart");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 860);
        setMinimumSize(new Dimension(1100, 800));
        setLocationRelativeTo(null);

        loadProducts();

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.setBackground(new Color(244, 246, 251));
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createCenter(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        refreshCatalog();
        refreshCart();
    }

    private void loadProducts() {
        allProducts.add(new Product("Wireless Mouse", "Electronics", 799, 25));
        allProducts.add(new Product("Bluetooth Headphones", "Electronics", 2499, 15));
        allProducts.add(new Product("USB-C Charger 20W", "Electronics", 1199, 30));
        allProducts.add(new Product("Smart Watch", "Electronics", 3999, 8));
        allProducts.add(new Product("Running Shoes", "Fashion", 2199, 12));
        allProducts.add(new Product("Cotton T-Shirt", "Fashion", 599, 40));
        allProducts.add(new Product("Denim Jacket", "Fashion", 2799, 10));
        allProducts.add(new Product("Laptop Backpack", "Accessories", 1499, 18));
        allProducts.add(new Product("Steel Water Bottle", "Accessories", 349, 50));
        allProducts.add(new Product("Notebook Pack (5)", "Stationery", 299, 60));
        allProducts.add(new Product("Ball Pen Set", "Stationery", 149, 100));
        allProducts.add(new Product("LED Desk Lamp", "Home", 899, 20));
    }

    // ------------------------------------------------------------ Building UI
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(43, 58, 103));
        header.setBorder(new EmptyBorder(16, 22, 16, 22));

        JLabel title = new JLabel("\uD83D\uDED2 QUICKCART ONLINE STORE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Online Shopping Cart Application \u2022 Browse \u2022 Add \u2022 Checkout");
        subtitle.setForeground(new Color(206, 214, 238));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createCenter() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);
        center.add(createSummaryCard(), BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridLayout(1, 2, 15, 0));
        middle.setOpaque(false);
        middle.add(createCatalogPanel());
        middle.add(createCartPanel());
        center.add(middle, BorderLayout.CENTER);

        center.add(createCheckoutPanel(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel createSummaryCard() {
        JPanel panel = card();
        panel.setLayout(new GridLayout(1, 3, 10, 5));
        itemsLabel = new JLabel();
        ordersLabel = new JLabel();
        panel.add(infoBlock("ITEMS IN CART", itemsLabel, new Color(36, 52, 71), 18));
        cartTotalLabel = new JLabel();
        panel.add(infoBlock("CART TOTAL (PAYABLE)", cartTotalLabel, new Color(20, 130, 85), 24));
        panel.add(infoBlock("ORDERS PLACED", ordersLabel, new Color(36, 52, 71), 18));
        return panel;
    }

    private JPanel infoBlock(String heading, JLabel value, Color color, int size) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(heading);
        h.setFont(new Font("SansSerif", Font.BOLD, 11));
        h.setForeground(new Color(95, 108, 122));
        value.setFont(new Font("SansSerif", Font.BOLD, size));
        value.setForeground(color);
        p.add(h);
        p.add(Box.createVerticalStrut(6));
        p.add(value);
        return p;
    }

    private JPanel createCatalogPanel() {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(8, 10));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(sectionTitle("Product Catalog"), BorderLayout.NORTH);

        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(0, 0, 0, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        categoryBox = new JComboBox<>(new String[]{"All", "Electronics", "Fashion", "Accessories", "Stationery", "Home"});
        categoryBox.addActionListener(e -> refreshCatalog());
        searchField = new JTextField();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshCatalog(); }
            public void removeUpdate(DocumentEvent e) { refreshCatalog(); }
            public void changedUpdate(DocumentEvent e) { refreshCatalog(); }
        });
        g.gridx = 0; g.weightx = 0; filters.add(new JLabel("Category:"), g);
        g.gridx = 1; g.weightx = 0.4; filters.add(categoryBox, g);
        g.gridx = 2; g.weightx = 0; filters.add(new JLabel("Search:"), g);
        g.gridx = 3; g.weightx = 0.6; filters.add(searchField, g);
        top.add(filters, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        catalogModel = new DefaultTableModel(new String[]{"Product", "Category", "Price (" + RUPEE + ")", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        catalogTable = new JTable(catalogModel);
        styleTable(catalogTable);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        panel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setOpaque(false);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        quantitySpinner.setPreferredSize(new Dimension(70, 34));
        JButton addButton = new JButton("Add to Cart");
        styleButton(addButton, new Color(43, 58, 103), Color.WHITE);
        addButton.addActionListener(e -> addToCart());
        bottom.add(new JLabel("Quantity:"));
        bottom.add(quantitySpinner);
        bottom.add(addButton);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(8, 10));
        panel.add(sectionTitle("Shopping Cart"), BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new String[]{"Item", "Price", "Qty", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));

        JButton removeButton = new JButton("Remove Selected");
        styleButton(removeButton, new Color(230, 234, 240), new Color(40, 52, 66));
        removeButton.addActionListener(e -> removeSelected());
        JButton clearButton = new JButton("Clear Cart");
        styleButton(clearButton, new Color(230, 234, 240), new Color(40, 52, 66));
        clearButton.addActionListener(e -> clearCart());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(removeButton);
        buttons.add(clearButton);

        couponField = new JTextField();
        JButton applyButton = new JButton("Apply Coupon");
        styleButton(applyButton, new Color(242, 140, 40), Color.WHITE);
        applyButton.addActionListener(e -> applyCoupon());
        JPanel coupon = new JPanel(new BorderLayout(8, 0));
        coupon.setOpaque(false);
        coupon.add(new JLabel("Coupon (SAVE10 / FLAT100):"), BorderLayout.WEST);
        coupon.add(couponField, BorderLayout.CENTER);
        coupon.add(applyButton, BorderLayout.EAST);

        JPanel summary = new JPanel(new GridLayout(5, 2, 4, 3));
        summary.setOpaque(false);
        subtotalValue = new JLabel(); discountValue = new JLabel(); gstValue = new JLabel();
        deliveryValue = new JLabel(); totalValue = new JLabel();
        addSummaryRow(summary, "Subtotal", subtotalValue, false);
        addSummaryRow(summary, "Discount", discountValue, false);
        addSummaryRow(summary, "GST (18%)", gstValue, false);
        addSummaryRow(summary, "Delivery (free above " + RUPEE + "1000)", deliveryValue, false);
        addSummaryRow(summary, "TOTAL", totalValue, true);

        south.add(buttons);
        south.add(Box.createVerticalStrut(8));
        south.add(coupon);
        south.add(Box.createVerticalStrut(8));
        south.add(summary);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addSummaryRow(JPanel p, String label, JLabel value, boolean bold) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, bold ? 15 : 13));
        value.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, bold ? 15 : 13));
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        if (bold) { l.setForeground(new Color(20, 130, 85)); value.setForeground(new Color(20, 130, 85)); }
        p.add(l);
        p.add(value);
    }

    private JPanel createCheckoutPanel() {
        JPanel panel = card();
        panel.setLayout(new BorderLayout(8, 8));
        panel.add(sectionTitle("Checkout"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2, 0, 2, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField();
        addressField = new JTextField();
        paymentBox = new JComboBox<>(new String[]{"Cash on Delivery", "UPI", "Credit / Debit Card", "Net Banking"});
        JButton placeOrder = new JButton("Place Order");
        styleButton(placeOrder, new Color(20, 130, 85), Color.WHITE);
        placeOrder.addActionListener(e -> placeOrder());

        g.gridy = 0;
        g.gridx = 0; g.weightx = 0.25; form.add(boldLabel("Customer Name"), g);
        g.gridx = 1; g.weightx = 0.45; form.add(boldLabel("Delivery Address"), g);
        g.gridx = 2; g.weightx = 0.2; form.add(boldLabel("Payment Method"), g);
        g.gridx = 3; g.weightx = 0; form.add(new JLabel(" "), g);
        g.gridy = 1;
        g.gridx = 0; g.weightx = 0.25; form.add(nameField, g);
        g.gridx = 1; g.weightx = 0.45; form.add(addressField, g);
        g.gridx = 2; g.weightx = 0.2; form.add(paymentBox, g);
        g.gridx = 3; g.weightx = 0; form.add(placeOrder, g);
        nameField.setPreferredSize(new Dimension(150, 34));
        addressField.setPreferredSize(new Dimension(150, 34));
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private JLabel boldLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(65, 78, 92));
        return l;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = new JLabel("Demo application \u2014 products, prices and coupons are illustrative; orders are kept only while the program runs.");
        note.setForeground(new Color(105, 116, 128));
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> dispose());
        footer.add(note, BorderLayout.CENTER);
        footer.add(exit, BorderLayout.EAST);
        return footer;
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 229, 238)), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    private JLabel sectionTitle(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 17));
        l.setForeground(new Color(35, 52, 71));
        return l;
    }

    private void styleButton(JButton b, Color bg, Color fg) {
        b.setFocusPainted(false);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
    }

    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.setFillsViewportHeight(true);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 1; i < t.getColumnCount(); i++) {
            if (i != 1 || t == cartTable) t.getColumnModel().getColumn(i).setCellRenderer(right);
        }
    }

    // ------------------------------------------------------------ Logic
    private void refreshCatalog() {
        if (catalogModel == null) return;
        String category = (String) categoryBox.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();
        catalogModel.setRowCount(0);
        visibleProducts.clear();
        for (Product p : allProducts) {
            boolean categoryOk = "All".equals(category) || p.category.equals(category);
            boolean searchOk = query.isEmpty() || p.name.toLowerCase().contains(query);
            if (categoryOk && searchOk) {
                visibleProducts.add(p);
                catalogModel.addRow(new Object[]{p.name, p.category, String.format("%.2f", p.price), p.stock});
            }
        }
    }

    private int quantityInCart(Product p) {
        for (CartItem item : cart) if (item.product == p) return item.quantity;
        return 0;
    }

    private void addToCart() {
        int row = catalogTable.getSelectedRow();
        if (row < 0) {
            error("Please select a product from the catalog first.");
            return;
        }
        Product p = visibleProducts.get(row);
        int qty = (Integer) quantitySpinner.getValue();
        int inCart = quantityInCart(p);
        if (p.stock == 0) {
            error(p.name + " is out of stock.");
            return;
        }
        if (inCart + qty > p.stock) {
            error("Only " + p.stock + " unit(s) of " + p.name + " are available (" + inCart + " already in your cart).");
            return;
        }
        boolean found = false;
        for (CartItem item : cart) {
            if (item.product == p) { item.quantity += qty; found = true; break; }
        }
        if (!found) cart.add(new CartItem(p, qty));
        quantitySpinner.setValue(1);
        refreshCart();
    }

    private void removeSelected() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            error("Please select an item in the cart to remove.");
            return;
        }
        cart.remove(row);
        if (cart.isEmpty()) appliedCoupon = null;
        refreshCart();
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            error("Your cart is already empty.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Remove all items from the cart?", "Clear Cart",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            cart.clear();
            appliedCoupon = null;
            couponField.setText("");
            refreshCart();
        }
    }

    private void applyCoupon() {
        String code = couponField.getText().trim().toUpperCase();
        if (cart.isEmpty()) {
            error("Add items to the cart before applying a coupon.");
            return;
        }
        if (code.isEmpty()) {
            error("Please enter a coupon code.");
            return;
        }
        if (code.equals("SAVE10")) {
            appliedCoupon = code;
        } else if (code.equals("FLAT100")) {
            if (subtotal() < 500) {
                error("FLAT100 needs a cart subtotal of at least " + RUPEE + "500.");
                return;
            }
            appliedCoupon = code;
        } else {
            error("Invalid coupon code: " + code);
            return;
        }
        refreshCart();
        JOptionPane.showMessageDialog(this, "Coupon " + code + " applied. You saved " + RUPEE
                + String.format(" %.2f!", discount()), "Coupon Applied", JOptionPane.INFORMATION_MESSAGE);
    }

    private double subtotal() {
        double s = 0;
        for (CartItem i : cart) s += i.subtotal();
        return s;
    }

    private double discount() {
        if ("SAVE10".equals(appliedCoupon)) return subtotal() * 0.10;
        if ("FLAT100".equals(appliedCoupon)) return 100.0;
        return 0;
    }

    private double gst() { return (subtotal() - discount()) * GST_RATE; }

    private double delivery() {
        if (cart.isEmpty()) return 0;
        return (subtotal() - discount()) >= FREE_DELIVERY_ABOVE ? 0 : DELIVERY_CHARGE;
    }

    private double grandTotal() { return subtotal() - discount() + gst() + delivery(); }

    private void refreshCart() {
        cartModel.setRowCount(0);
        int items = 0;
        for (CartItem i : cart) {
            cartModel.addRow(new Object[]{i.product.name, String.format("%.2f", i.product.price), i.quantity,
                    String.format("%.2f", i.subtotal())});
            items += i.quantity;
        }
        subtotalValue.setText(money(subtotal()));
        discountValue.setText(appliedCoupon == null ? money(0) : "- " + money(discount()) + "  (" + appliedCoupon + ")");
        gstValue.setText(money(gst()));
        deliveryValue.setText(cart.isEmpty() ? money(0) : (delivery() == 0 ? "FREE" : money(delivery())));
        totalValue.setText(money(grandTotal()));

        itemsLabel.setText(items + (items == 1 ? " item" : " items"));
        cartTotalLabel.setText(money(grandTotal()));
        ordersLabel.setText(String.valueOf(ordersPlaced));
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            error("Your cart is empty. Add at least one product before placing an order.");
            return;
        }
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        if (name.isEmpty()) {
            error("Please enter the customer name.");
            nameField.requestFocus();
            return;
        }
        if (address.isEmpty()) {
            error("Please enter the delivery address.");
            addressField.requestFocus();
            return;
        }

        String orderId = "ORD-" + nextOrderNo++;
        StringBuilder sb = new StringBuilder();
        sb.append("ORDER CONFIRMATION\n");
        sb.append("============================================\n");
        sb.append(String.format("Order ID : %s%n", orderId));
        sb.append(String.format("Customer : %s%n", name));
        sb.append(String.format("Address  : %s%n", address));
        sb.append(String.format("Payment  : %s%n", paymentBox.getSelectedItem()));
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-22s %4s %8s %9s%n", "Item", "Qty", "Price", "Amount"));
        sb.append("--------------------------------------------\n");
        for (CartItem i : cart) {
            sb.append(String.format("%-22s %4d %8.2f %9.2f%n", shorten(i.product.name, 22), i.quantity,
                    i.product.price, i.subtotal()));
            i.product.stock -= i.quantity;
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-30s %12.2f%n", "Subtotal (" + RUPEE + ")", subtotal()));
        sb.append(String.format("%-30s %12.2f%n", "Discount (" + RUPEE + ")", -discount()));
        sb.append(String.format("%-30s %12.2f%n", "GST 18% (" + RUPEE + ")", gst()));
        sb.append(String.format("%-30s %12.2f%n", "Delivery (" + RUPEE + ")", delivery()));
        sb.append("============================================\n");
        sb.append(String.format("%-30s %12.2f%n", "TOTAL PAID (" + RUPEE + ")", grandTotal()));
        sb.append("\nThank you for shopping with QuickCart!");

        JTextArea receipt = new JTextArea(sb.toString());
        receipt.setEditable(false);
        receipt.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        receipt.setBorder(new EmptyBorder(8, 8, 8, 8));

        ordersPlaced++;
        cart.clear();
        appliedCoupon = null;
        couponField.setText("");
        refreshCatalog();
        refreshCart();

        JOptionPane.showMessageDialog(this, receipt, "Order Placed Successfully", JOptionPane.INFORMATION_MESSAGE);
    }

    private String shorten(String s, int max) { return s.length() <= max ? s : s.substring(0, max - 1) + "."; }

    private String money(double v) { return RUPEE + " " + String.format("%.2f", v); }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the default Swing look and feel.
            }
            new OnlineShoppingCartGUI().setVisible(true);
        });
    }
}
