package com.supplychain.model;

import jakarta.persistence.*;

@Entity
public class ProductEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productId;
    private String action;
    private String actor;
    private String transactionHash;

    // Default Constructor (Needed for JPA)
    public ProductEvent() {}

    // Constructor with fields
    public ProductEvent(String productId, String action, String actor, String transactionHash) {
        this.productId = productId;
        this.action = action;
        this.actor = actor;
        this.transactionHash = transactionHash;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }

    public String getTransactionHash() { return transactionHash; }
    public void setTransactionHash(String transactionHash) { this.transactionHash = transactionHash; }
}
