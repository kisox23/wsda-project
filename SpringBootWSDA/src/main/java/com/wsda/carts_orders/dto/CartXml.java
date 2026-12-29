package com.wsda.carts_orders.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;

@JacksonXmlRootElement(localName = "carrello")
public class CartXml {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "elemento")
    private List<CartItemXml> items;

    public CartXml() {}

    public CartXml(List<CartItemXml> items) {
        this.items = items;
    }

    public List<CartItemXml> getItems() { return items; }
    public void setItems(List<CartItemXml> items) { this.items = items; }
}