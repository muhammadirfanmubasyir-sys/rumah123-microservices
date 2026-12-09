package com.irfan.mubasyir.demo.service;

import com.irfan.mubasyir.demo.dto.GetListingResponse;
import com.irfan.mubasyir.demo.dto.ListingDto;
import com.irfan.mubasyir.demo.dto.ListingRequest;
import com.irfan.mubasyir.demo.dto.CreateListingResponse;
import com.irfan.mubasyir.demo.model.Listing;
import com.irfan.mubasyir.demo.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ListingService {
    private final ListingRepository listingRepository;

    public CreateListingResponse createListing(ListingRequest listingRequest) {
        Integer saiki = (int) Instant.now().getEpochSecond();

        Listing listing = Listing.builder()
                .userId(listingRequest.getUserId())
                .price(listingRequest.getPrice())
                .listingType(listingRequest.getListingType())
                .createdAt(saiki)
                .updatedAt(saiki)
                .build();

        Listing newListing = listingRepository.save(listing);
        log.debug("LISTING IS CREATED SUCCESSFULLY, ID = " +  newListing.getId());

        ListingDto listingDto =   ListingDto.builder()
                .id(newListing.getId())
                .userId(newListing.getUserId())
                .price(newListing.getPrice())
                .listingType(newListing.getListingType())
                .createdAt(newListing.getCreatedAt())
                .updatedAt(newListing.getUpdatedAt())
                .build();

        return CreateListingResponse.builder()
                .result(true)
                .listing(listingDto)
                .build();
    }

    public GetListingResponse getAllListings(int pageNum, int pageSize, String userId) {
        // Create Pageable instance (Note: Page indices are 0-based)
        Sort sort = Sort.by("createdAt").descending();
        if (pageNum >= 1) pageNum -= 1;
        else pageNum = 0;

        if (pageSize <= 0) pageSize = 10;

        Pageable pageable = PageRequest.of(pageNum, pageSize, sort);

        Page<Listing> pageOfListing;

        if (StringUtils.hasText(userId)) {
            pageOfListing = listingRepository.findByUserId(Integer.valueOf(userId), pageable);
            log.debug("listingRepository.findByUserId called");
        } else {
            pageOfListing = listingRepository.findAll(pageable);
            log.debug("listingRepository.findAll called");
        }

        List<ListingDto> objListingDto = pageOfListing
                        .stream()
                        .map(listing -> new ListingDto(listing.getId(), listing.getUserId(), listing.getListingType(), listing.getPrice(), listing.getCreatedAt(), listing.getUpdatedAt()))
                        .toList();

        return GetListingResponse.builder()
                .result(true)
                .listings(objListingDto)
                .build();
    }
}
