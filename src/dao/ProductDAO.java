
package dao;

import config.DBConnection;
import model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // DISPLAY ACTIVE PRODUCTS
    public List<Product> findAll(String search)
            throws SQLException {

        return findProducts(search, true);
    }

    // DISPLAY ARCHIVED PRODUCTS
    public List<Product> findArchived(String search)
            throws SQLException {

        return findProducts(search, false);
    }

    // RETRIEVE ACTIVE OR ARCHIVED PRODUCTS
    private List<Product> findProducts(
            String search, boolean active)
            throws SQLException {

        List<Product> list = new ArrayList<>();

        String sql = "SELECT product_id, barcode, "
                + "product_name, category, price, stock "
                + "FROM products WHERE is_active=? AND "
                + "(barcode LIKE ? OR product_name LIKE ?) "
                + "ORDER BY product_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, active ? 1 : 0);
            ps.setString(2, "%" + search + "%");
            ps.setString(3, "%" + search + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    list.add(new Product(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getDouble(5),
                        rs.getInt(6)
                    ));
                }
            }
        }

        return list;
    }

    // ADD NEW PRODUCT
    public void insert(Product p) throws SQLException {

        String sql = "INSERT INTO products"
                + "(barcode, product_name, category, price, stock) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getBarcode());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getCategory());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());

            ps.executeUpdate();
        }
    }

    // UPDATE EXISTING PRODUCT
    public void update(Product p) throws SQLException {

        String sql = "UPDATE products SET "
                + "barcode=?, product_name=?, category=?, "
                + "price=?, stock=? WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getBarcode());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getCategory());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setInt(6, p.getProductId());

            ps.executeUpdate();
        }
    }

    // ARCHIVE PRODUCT
    public void deactivate(int id) throws SQLException {

        String sql = "UPDATE products SET is_active=0 "
                + "WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // RESTORE ARCHIVED PRODUCT
    public void restore(int id) throws SQLException {

        String sql = "UPDATE products SET is_active=1 "
                + "WHERE product_id=? AND is_active=0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "Archived product not found."
                );
            }
        }
    }

    // FIND ARCHIVED PRODUCT BY EXACT BARCODE
    public Product findArchivedByBarcode(String barcode)
            throws SQLException {

        String sql = "SELECT product_id, barcode, "
                + "product_name, category, price, stock "
                + "FROM products "
                + "WHERE barcode=? AND is_active=0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, barcode);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Product(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getDouble(5),
                        rs.getInt(6)
                    );
                }
            }
        }

        return null;
    }
}
