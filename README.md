# Online Shopping Cart Application GUI (Java Swing)

## Project Overview
A desktop Online Shopping Cart application built with Java Swing. It demonstrates GUI programming concepts including AWT, Swing components, event handling, and layout managers.

## Features
- Product catalog table with name, category, price and stock.
- Filter products by category (combo box) and search by name (live filtering).
- Choose a quantity with a spinner and add products to the cart.
- Cart table with quantity and subtotal; Remove Selected and Clear Cart options.
- Coupon codes: `SAVE10` (10% off) and `FLAT100` (₹100 off, minimum subtotal ₹500).
- Automatic bill: Subtotal − Discount + GST (18%) + Delivery (₹49, free when the amount after discount is ₹1000 or more).
- Checkout with customer name, delivery address and payment method, followed by an order confirmation receipt.
- Stock is reduced after an order and the Orders Placed counter is updated.
- Validation for: no product selected, quantity above available stock, invalid coupon, empty cart, missing name and missing address.
- Success, confirmation and error messages using `JOptionPane`.

## Example
Wireless Mouse ×2 + Cotton T-Shirt ×1 + Notebook Pack ×3 = ₹3094.00
With SAVE10: ₹3094.00 − ₹309.40 + GST ₹501.23 + Delivery ₹0.00 = **₹3285.83**

## Concepts Used
- **AWT:** `Color`, `Font`, `Dimension`, `Insets`, `GridLayout`, `BorderLayout`, `GridBagLayout`, `FlowLayout`.
- **Swing:** `JFrame`, `JPanel`, `JLabel`, `JTextField`, `JComboBox`, `JSpinner`, `JButton`, `JTable`, `JScrollPane`, `JTextArea`, `JOptionPane`.
- **Event Handling:** `ActionListener` on buttons and the category combo box, and `DocumentListener` for live search.
- **Layout Managers:** `BorderLayout`, `GridLayout`, `GridBagLayout`, `BoxLayout`, `FlowLayout`.
- **Table Model:** `DefaultTableModel` for the catalog and the cart.
- **OOP:** `Product` and `CartItem` classes to model the data.

## Requirements
- JDK 8 or later
- Any Java IDE (IntelliJ IDEA, Eclipse, NetBeans, VS Code) or a terminal

## Project Structure
```text
OnlineShoppingCartGUI/
├── OnlineShoppingCartGUI.java
├── OnlineShoppingCart_Output.pdf
└── README.md
```

## How to Run

### Using Terminal / Command Prompt
1. Extract the ZIP file.
2. Open a terminal in the extracted `OnlineShoppingCartGUI` folder.
3. Compile: `javac OnlineShoppingCartGUI.java`
4. Run: `java OnlineShoppingCartGUI`

### Using an IDE
1. Create or open a Java project.
2. Add `OnlineShoppingCartGUI.java` to the source folder.
3. Run the `main()` method.

## How to Use
1. Launch the application.
2. Pick a category or search, select a product, set the quantity and click **Add to Cart**.
3. Optionally enter a coupon code and click **Apply Coupon**.
4. Enter the customer name, delivery address and payment method.
5. Click **Place Order** to see the receipt.

## Important Note
Educational demonstration only. Products, prices and coupons are illustrative. No database is used and orders are not saved after the program closes.
