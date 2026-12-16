package com.wsda.carts_orders.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_element")
public class CartElement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userID = 1L;

    @Column(name = "product_id", nullable = false)
    private Long productID;

    @Column(nullable = false)
    private String name;

    @Column(name = "unit_price", nullable = false)
    private Double unitPrice;

    @Column(nullable = false)
    private Integer quantity;

    private String image;

    public CartElement() {}

    public CartElement(Long userID, Long productID, String name, Double unitPrice, Integer quantity, String image) {
        this.userID = userID;
        this.productID = productID;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.image = image;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userID; }
    public void setUserId(Long userID) { this.userID = userID; }

    public Long getProductID() { return productID; }
    public void setProductID(Long productID) { this.productID = productID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
