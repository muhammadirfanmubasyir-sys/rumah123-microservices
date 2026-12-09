package com.irfan.mubasyir.demo.controller;

import com.irfan.mubasyir.demo.dto.CreateListingResponse;
import com.irfan.mubasyir.demo.dto.GetListingResponse;
import com.irfan.mubasyir.demo.dto.ListingRequest;
import com.irfan.mubasyir.demo.service.ListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/listings")
@RequiredArgsConstructor
@Slf4j
public class ListingController {
    private final ListingService listingService;

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CreateListingResponse createListing(@Valid @ModelAttribute ListingRequest listingRequest) {
        log.debug("BEFORE createListing !!!");
        return listingService.createListing(listingRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetListingResponse getAllListings(
            @RequestParam(name = "page_num", required = false, defaultValue = "1") int pageNum,
            @RequestParam(name = "page_size", required = false, defaultValue = "10") int pageSize,
            @RequestParam(name = "user_id", required = false) String userId
    ) {
        return listingService.getAllListings(pageNum, pageSize, userId);
    }
}
