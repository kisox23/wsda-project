package com.wsda.carts_orders.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.wsda.carts_orders.model.Order;
import java.util.List;

@JacksonXmlRootElement(localName = "order")
public class OrderXml {

    @JacksonXmlProperty(localName = "id")
    private Long id;

    @JacksonXmlProperty(localName = "date")
    private String orderDate;

    @JacksonXmlProperty(localName = "total")
    private Double total;

    @JacksonXmlProperty(localName = "state")
    private String state;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "elemento")
    private List<CartItemXml> items;

    public OrderXml() {}

    public OrderXml(Order order) {
        this.id = order.getId();
        this.orderDate = order.getOrderDate().toString();
        this.total = order.getTotal();
        this.state = order.getState();
        this.items = order.getDetails().stream()
                .map(CartItemXml::new)
                .toList();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public List<CartItemXml> getItems() { return items; }
    public void setItems(List<CartItemXml> items) { this.items = items; }
}