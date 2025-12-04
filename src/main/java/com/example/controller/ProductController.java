package com.example.controller;

import com.example.dao.ProductDAO;
import com.example.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ProductController {

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> nameCol;
    @FXML private TableColumn<Product, Double> priceCol;
    @FXML private TableColumn<Product, Integer> quantityCol;

    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ProductDAO productDAO = new ProductDAO();

    @FXML
    public void initialize() {
        // Cấu hình các cột trong TableView
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        productTable.setItems(productList);

        // Load dữ liệu khi khởi tạo
        loadProducts();

        // Lắng nghe sự kiện click trên TableView để hiển thị dữ liệu lên form
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showProductDetails(newValue)
        );
    }

    private void loadProducts() {
        productList.clear();
        productList.addAll(productDAO.getAllProducts());
    }

    private void showProductDetails(Product product) {
        if (product != null) {
            nameField.setText(product.getName());
            priceField.setText(String.valueOf(product.getPrice()));
            quantityField.setText(String.valueOf(product.getQuantity()));
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        nameField.clear();
        priceField.clear();
        quantityField.clear();
    }

    @FXML // Thao tác CREATE
    private void handleAddProduct() {
        try {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            Product newProduct = new Product(name, price, quantity);
            productDAO.addProduct(newProduct);

            productList.add(newProduct);
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm sản phẩm mới!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi đầu vào", "Giá và Số lượng phải là số.");
        }
    }

    @FXML // Thao tác UPDATE
    private void handleUpdateProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct != null) {
            try {
                // Cập nhật thông tin từ các trường input vào đối tượng đã chọn
                selectedProduct.setName(nameField.getText());
                selectedProduct.setPrice(Double.parseDouble(priceField.getText()));
                selectedProduct.setQuantity(Integer.parseInt(quantityField.getText()));

                if (productDAO.updateProduct(selectedProduct)) {
                    // Refresh TableView
                    productTable.refresh();
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật sản phẩm!");
                } else {
                    showAlert(Alert.AlertType.WARNING, "Lỗi", "Không tìm thấy sản phẩm để cập nhật.");
                }

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi đầu vào", "Giá và Số lượng phải là số.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Không chọn", "Vui lòng chọn một sản phẩm trong bảng.");
        }
    }

    @FXML // Thao tác DELETE
    private void handleDeleteProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct != null) {
            if (productDAO.deleteProduct(selectedProduct.getId())) {
                productList.remove(selectedProduct);
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa sản phẩm!");
            } else {
                showAlert(Alert.AlertType.WARNING, "Lỗi", "Không thể xóa sản phẩm.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Không chọn", "Vui lòng chọn một sản phẩm trong bảng.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}