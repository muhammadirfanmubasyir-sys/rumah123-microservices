package com.irfan.mubasyir.demo.service;


import com.irfan.mubasyir.demo.dto.CreateListingResponse;
import com.irfan.mubasyir.demo.dto.ListingDto;
import com.irfan.mubasyir.demo.dto.ListingRequest;
import com.irfan.mubasyir.demo.model.Listing;
import com.irfan.mubasyir.demo.model.ListingType;
import com.irfan.mubasyir.demo.repository.ListingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Listing Service CreateListing Unit Tests")
public class ListingServiceCreateListingTest {
    @Mock
    private ListingRepository listingRepository;

    @InjectMocks
    private ListingService listingService;

    private ListingRequest listingRequest;
    private Listing savedListing;
    private ListingDto listingDto;
    private CreateListingResponse expectedResponse;

    private Integer price = 4000;
    private Integer userId = 1;
    private Integer saikiInMS = 1796802151;

    @BeforeEach
    void setUp() {

        listingRequest = ListingRequest.builder()
                .userId(userId)
                .listingType(ListingType.rent)
                .price(price)
                .build();

        savedListing = Listing.builder()
                .id(1)
                .userId(userId)
                .price(price)
                .listingType(ListingType.rent)
                .createdAt(saikiInMS)
                .updatedAt(saikiInMS)
                .build();

        listingDto = ListingDto.builder()
                .id(1)
                .userId(userId)
                .price(price)
                .listingType(ListingType.rent)
                .createdAt(saikiInMS)
                .updatedAt(saikiInMS)
                .build();

        expectedResponse = CreateListingResponse.builder()
                .result(true)
                .listing(listingDto)
                .build();
    }

    @Test
    @DisplayName("Should successfully create a new listing")
    void testCreateListingSuccess() {
        when(listingRepository.save(any(Listing.class))).thenReturn(savedListing);

        CreateListingResponse response = listingService.createListing(listingRequest);

        assertNotNull(response);
        assertEquals(expectedResponse.isResult(), response.isResult());
        assertEquals(expectedResponse.getListing().getId(), response.getListing().getId());
        assertEquals(expectedResponse.getListing().getUserId(), response.getListing().getUserId());
        assertEquals(expectedResponse.getListing().getPrice(), response.getListing().getPrice());
        assertEquals(expectedResponse.getListing().getListingType().name(), response.getListing().getListingType().name());
        assertEquals(expectedResponse.getListing().getCreatedAt(), response.getListing().getCreatedAt());
        assertEquals(expectedResponse.getListing().getUpdatedAt(), response.getListing().getUpdatedAt());

        verify(listingRepository).save(any(Listing.class));
        verifyNoMoreInteractions(listingRepository);
    }
}

