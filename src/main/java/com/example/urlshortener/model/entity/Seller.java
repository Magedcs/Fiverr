package com.example.urlshortener.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sellers")
public class Seller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToOne(mappedBy = "seller", cascade = CascadeType.ALL, orphanRemoval = true)
    private SellerWallet wallet;

    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL)
    private List<Link> links = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        // Initialize wallet if not present
        if (this.wallet == null) {
            this.wallet = new SellerWallet();
            this.wallet.setSeller(this);
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public SellerWallet getWallet() {
        return wallet;
    }

    public void setWallet(SellerWallet wallet) {
        this.wallet = wallet;
    }

    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Helper methods
    public void addLink(Link link) {
        links.add(link);
        link.setSeller(this);
    }

    public void removeLink(Link link) {
        links.remove(link);
        link.setSeller(null);
    }
}