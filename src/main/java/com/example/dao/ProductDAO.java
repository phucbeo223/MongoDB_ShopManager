package com.example.dao;

import com.example.model.Product;
import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private static final String CONNECTION_STRING = "mongodb://localhost:27017"; // Thay đổi nếu cần
    private static final String DATABASE_NAME = "SaleManagerDB";
    private static final String COLLECTION_NAME = "products";

    private final MongoCollection<Document> productCollection;

    public ProductDAO() {
        try {
            MongoClient mongoClient = MongoClients.create(CONNECTION_STRING);
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            productCollection = database.getCollection(COLLECTION_NAME);
        } catch (Exception e) {
            System.err.println("Lỗi kết nối MongoDB: " + e.getMessage());
            throw new RuntimeException("Không thể kết nối đến MongoDB", e);
        }
    }

    // CREATE - Thêm sản phẩm mới
    public void addProduct(Product product) {
        Document doc = new Document("name", product.getName())
                .append("price", product.getPrice())
                .append("quantity", product.getQuantity());
        productCollection.insertOne(doc);
        // Cập nhật ObjectId cho đối tượng Product đã thêm
        product.setId(doc.getObjectId("_id"));
    }

    // READ - Đọc tất cả sản phẩm
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        try (MongoCursor<Document> cursor = productCollection.find().iterator()) {
            while (cursor.hasNext()) {
                products.add(documentToProduct(cursor.next()));
            }
        }
        return products;
    }

    // UPDATE - Cập nhật sản phẩm
    public boolean updateProduct(Product product) {
        return productCollection.updateOne(
                Filters.eq("_id", product.getId()),
                Updates.combine(
                        Updates.set("name", product.getName()),
                        Updates.set("price", product.getPrice()),
                        Updates.set("quantity", product.getQuantity())
                )
        ).getModifiedCount() > 0;
    }

    // DELETE - Xóa sản phẩm
    public boolean deleteProduct(ObjectId id) {
        return productCollection.deleteOne(Filters.eq("_id", id)).getDeletedCount() > 0;
    }

    // Ánh xạ Document của MongoDB sang đối tượng Product
    private Product documentToProduct(Document doc) {
        return new Product(
                doc.getObjectId("_id"),
                doc.getString("name"),
                doc.getDouble("price"),
                doc.getInteger("quantity")
        );
    }
}