package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {

    /**
     * Find a seller by email
     */
    Optional<Seller> findByEmail(String email);

    /**
     * Check if a seller with this email already exists
     */
    boolean existsByEmail(String email);
}