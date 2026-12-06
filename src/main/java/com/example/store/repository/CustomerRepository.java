package com.example.store.repository;

import com.example.store.entity.Customer;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Loads customers with their orders in a single round trip, avoiding N+1 lazy loading. */
    @Override
    @EntityGraph(attributePaths = "orders")
    List<Customer> findAll();

    /**
     * Case-insensitive LIKE match against the customer name. The pattern must already be lower-cased, wrapped in
     * wildcards and have LIKE metacharacters escaped with '!'. Backed by a trigram index on lower(name).
     */
    @EntityGraph(attributePaths = "orders")
    @Query("select c from Customer c where lower(c.name) like :pattern escape '!'")
    List<Customer> findByNameLike(@Param("pattern") String pattern);
}
