# JavaPOS Arcade Edition
## System Interface Documentation

**Designed by:** Dara San E. Arong

This documentation presents the completed interfaces and functionalities of the JavaPOS Arcade Edition, developed using Java Swing, Apache NetBeans, and XAMPP MySQL.

---

## Figure 1. Login Form

![Login Form](01_LoginForm.png.png)

The Login Form allows administrators and cashiers to access the POS system using their registered username and password. The system validates their credentials before granting access.

---

## Figure 2. Administrator Dashboard

![Administrator Dashboard](02_MainForm_Admin.png.png)

The Administrator Dashboard displays inventory statistics, total sales, stock status, and navigation buttons for managing the POS system.

---

## Figure 3. Product Management Form

![Product Management](03_ProductForm.png.png)

The Product Management Form allows the administrator to add, update, search, and archive products. It displays product information, including barcode, product name, category, price, quantity, and stock status.

---

## Figure 4. Archive Confirmation Dialog

![Archive Confirmation](04_ProductForm_Archived1.png.png)

The Archive Confirmation Dialog asks the administrator to confirm the selected action before archiving a product. This prevents accidental removal of products from the active inventory.

---

## Figure 5. Archived Products Interface

![Archived Products](05_ProductForm_Archived2.png.png)

The Archived Products Interface displays previously archived products without permanently deleting their database records. It allows the administrator to restore products to the active inventory.

---

## Figure 6. Point of Sale Form

![Point of Sale](06_POSForm.png.png)

The Point of Sale Form allows users to select products, manage cart quantities, calculate transaction totals, accept customer payments, and process checkout.

---

## Figure 7. Transaction Receipt

![Transaction Receipt](07_Receipt.png.png)

The Transaction Receipt displays the receipt number, transaction date, purchased products, quantities, total amount, payment, and change. Successful transactions are recorded in the database, and product stocks are automatically updated.

---

## Figure 8. Sales Report Form

![Sales Report](08_SalesReportForm.png.png)

The Sales Report Form displays recorded sales transactions and total sales for a selected date. It helps users monitor daily sales performance.

---

## Figure 9. Cashier Dashboard

![Cashier Dashboard](09_MainForm_Cashier.png.png)

The Cashier Dashboard provides access to authorized POS functions while restricting product management to administrators.

---

## Technologies Used

- Java Swing
- Apache NetBeans IDE
- XAMPP
- MySQL Database
- JDBC Connector
- GitHub

---

## Conclusion

The JavaPOS Arcade Edition demonstrates a functional point-of-sale system with user authentication, inventory management, product archiving and restoration, sales processing, receipt generation, automatic stock deduction, and daily sales reporting.

The system features an arcade-inspired interface designed to provide a visually appealing and user-friendly experience.
