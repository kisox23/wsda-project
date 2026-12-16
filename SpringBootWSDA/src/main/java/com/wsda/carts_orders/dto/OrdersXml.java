package com.wsda.carts_orders.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;

@JacksonXmlRootElement(localName = "orders")
public class OrdersXml {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "order")
    private List<OrderXml> orders;

    public OrdersXml() {}

    public OrdersXml(List<OrderXml> orders) {
        this.orders = orders;
    }

    public List<OrderXml> getOrders() { return orders; }
    public void setOrders(List<OrderXml> orders) { this.orders = orders; }
}