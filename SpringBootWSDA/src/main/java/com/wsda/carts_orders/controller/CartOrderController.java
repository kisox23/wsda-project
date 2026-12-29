package com.wsda.carts_orders.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.wsda.carts_orders.dto.CartItemXml;
import com.wsda.carts_orders.dto.CartXml;
import com.wsda.carts_orders.dto.OrderXml;
import com.wsda.carts_orders.dto.OrdersXml;
import com.wsda.carts_orders.model.CartElement;
import com.wsda.carts_orders.model.Order;
import com.wsda.carts_orders.model.OrderDetail;
import com.wsda.carts_orders.repository.CartElementRepo;
import com.wsda.carts_orders.repository.OrderRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Permette chiamate AJAX anche se servite da porte diverse
public class CartOrderController {

    private final CartElementRepo cartRepo;
    private final OrderRepo orderRepo;
    private final RestClient restClient;
    private final XmlMapper xmlMapper;

    // Utente fittizio di default (predisposizione multi-utente)
    private static final Long DEFAULT_USER_ID = 1L;

    // URL base del Servizio 2 (Jakarta EE Catalogo su Tomcat porta 8081)
    private static final String CATALOG_SERVICE_URL = "http://localhost:8081/catalogo/api/prodotti";

    // Dependency Injection tramite costruttore: Spring fornisce automaticamente i Repository
    public CartOrderController(CartElementRepo cartRepo, OrderRepo orderRepo) {
        this.cartRepo = cartRepo;
        this.orderRepo = orderRepo;
        this.restClient = RestClient.create();
        this.xmlMapper = new XmlMapper();
    }

    // 1. LEGGI IL CARRELLO CORRENTE (GET /api/cart)
    @GetMapping(value = "/cart", produces = MediaType.APPLICATION_XML_VALUE)
    public CartXml getCart() {
        Long userID = DEFAULT_USER_ID;
        List<CartItemXml> items = cartRepo.findByUserID(userID).stream()
                .map(CartItemXml::new)
                .toList();
        return new CartXml(items);
    }

    // 2. AGGIUNGI PRODOTTO AL CARRELLO (POST /api/cart/add)
    @PostMapping(value = "/cart/add", produces = MediaType.APPLICATION_XML_VALUE)
    public CartXml addToCart(
            @RequestParam Long productID,
            @RequestParam(defaultValue = "1") Integer quantity) {

        Long userID = DEFAULT_USER_ID;
        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }

        Optional<CartElement> existing = cartRepo.findByUserIDAndProductID(userID, productID);

        if (existing.isPresent()) {
            // Se il prodotto è già nel carrello, incrementa la quantità
            CartElement element = existing.get();
            element.setQuantity(element.getQuantity() + quantity);
            cartRepo.save(element);
        } else {
            // Altrimenti interroga il servizio Jakarta EE per recuperare i dettagli ufficiali
            ProductInfo info = fetchProductFromCatalog(productID);
            CartElement newElement = new CartElement(
                    userID,
                    productID,
                    info.name(),
                    info.unitPrice(),
                    quantity,
                    info.image()
            );
            cartRepo.save(newElement);
        }

        return getCart();
    }

    // 3. AGGIORNA QUANTITÀ DI UN ARTICOLO (POST /api/cart/update)
    @PostMapping(value = "/cart/update", produces = MediaType.APPLICATION_XML_VALUE)
    public CartXml updateQuantity(
            @RequestParam Long productID,
            @RequestParam Integer quantity) {

        Long userID = DEFAULT_USER_ID;
        CartElement element = cartRepo.findByUserIDAndProductID(userID, productID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not in cart"));

        if (quantity <= 0) {
            cartRepo.delete(element);
        } else {
            element.setQuantity(quantity);
            cartRepo.save(element);
        }

        return getCart();
    }

    // 4. RIMUOVI UN ARTICOLO DAL CARRELLO (POST /api/cart/remove)
    @PostMapping(value = "/cart/remove", produces = MediaType.APPLICATION_XML_VALUE)
    public CartXml removeFromCart(
            @RequestParam Long productID) {

        Long userID = DEFAULT_USER_ID;
        cartRepo.findByUserIDAndProductID(userID, productID)
                .ifPresent(cartRepo::delete);

        return getCart();
    }

    // 5. CHECKOUT: TRASFORMA IL CARRELLO IN ORDINE E SVUOTA IL CARRELLO (POST /api/orders/checkout)
    @PostMapping(value = "/orders/checkout", produces = MediaType.APPLICATION_XML_VALUE)
    @Transactional
    public OrderXml checkout() {
        Long userID = DEFAULT_USER_ID;
        List<CartElement> cartElements = cartRepo.findByUserID(userID);

        if (cartElements.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        double total = cartElements.stream()
                .mapToDouble(el -> el.getUnitPrice() * el.getQuantity())
                .sum();

        Order order = new Order(userID, LocalDateTime.now(), total);

        for (CartElement el : cartElements) {
            OrderDetail detail = new OrderDetail(
                    el.getProductID(),
                    el.getName(),
                    el.getUnitPrice(),
                    el.getQuantity(),
                    el.getImage()
            );
            order.addDetail(detail);
        }

        Order savedOrder = orderRepo.save(order);
        cartRepo.deleteByUserID(userID);

        return new OrderXml(savedOrder);
    }

    // 6. STORICO ORDINI DELL'UTENTE (GET /api/orders)
    @GetMapping(value = "/orders", produces = MediaType.APPLICATION_XML_VALUE)
    public OrdersXml getOrders() {
        Long userID = DEFAULT_USER_ID;
        List<OrderXml> orders = orderRepo.findByUserIDOrderByOrderDateDesc(userID).stream()
                .map(OrderXml::new)
                .toList();
        return new OrdersXml(orders);
    }

    // --- Metodo di supporto: chiamata HTTP al Servizio Catalogo (Jakarta EE) ---
    private ProductInfo fetchProductFromCatalog(Long productID) {
        try {
            String xmlResponse = restClient.get()
                    .uri(CATALOG_SERVICE_URL + "?id=" + productID)
                    .retrieve()
                    .body(String.class);

            JsonNode root = xmlMapper.readTree(xmlResponse);
            // Gestisce sia il caso in cui la risposta sia <prodotto>...</prodotto> sia <prodotti><prodotto>...</prodotto></prodotti>
            JsonNode productNode = root.has("prodotto") ? root.get("prodotto") : root;
            if (productNode.isArray()) {
                productNode = productNode.get(0);
            }

            String name = productNode.path("nome").asText("Prodotto #" + productID);
	    double price = productNode.path("prezzo").asDouble(0.0);
	    String image = productNode.path("immagine").asText("images/cart.png");

            return new ProductInfo(name, price, image);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to fetch product " + productID + " from Catalog service",
                    e
            );
        }
    }

    // Record Java compatto per contenere temporaneamente i dati ricevuti dal Catalogo
    private record ProductInfo(String name, double unitPrice, String image) {}
}