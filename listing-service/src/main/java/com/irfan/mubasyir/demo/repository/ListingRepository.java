package com.irfan.mubasyir.demo.repository;

import com.irfan.mubasyir.demo.model.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public interface ListingRepository extends JpaRepository<Listing, Integer> {
    // Returns an Optional when expecting a single unique result
    // Returns a List when multiple records might match
    Page<Listing> findByUserId(Integer userId, Pageable pageable);
}
