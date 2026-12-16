package com.wsda.carts_orders.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.wsda.carts_orders.model.CartElement;
import com.wsda.carts_orders.model.OrderDetail;

public class CartItemXml {

    @JacksonXmlProperty(localName = "product_id")
    private Long productID;

    @JacksonXmlProperty(localName = "name")
    private String name;

    @JacksonXmlProperty(localName = "unit_price")
    private Double unitPrice;

    @JacksonXmlProperty(localName = "quantity")
    private Integer quantity;

    @JacksonXmlProperty(localName = "image")
    private String image;

    public CartItemXml() {}

    // Converte una riga del carrello (CartElement) in elemento XML
    public CartItemXml(CartElement element) {
        this.productID = element.getProductID();
        this.name = element.getName();
        this.unitPrice = element.getUnitPrice();
        this.quantity = element.getQuantity();
        this.image = element.getImage();
    }

    // Converte una riga di un ordine passato (OrderDetail) in elemento XML
    public CartItemXml(OrderDetail detail) {
        this.productID = detail.getProductID();
        this.name = detail.getName();
        this.unitPrice = detail.getUnitPrice();
        this.quantity = detail.getQuantity();
        this.image = detail.getImage();
    }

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