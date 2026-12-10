package com.irfan.mubasyir.demo.service;

import com.irfan.mubasyir.demo.dto.GetListingResponse;
import com.irfan.mubasyir.demo.model.Listing;
import com.irfan.mubasyir.demo.model.ListingType;
import com.irfan.mubasyir.demo.repository.ListingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Listing Service getAllListings Unit Tests")
public class ListingServiceGetAllListingsTest {

    @Mock
    private ListingRepository listingRepository;

    @InjectMocks
    private ListingService listingService;

    private Listing buildListing(Integer id, Integer userId, ListingType type, Integer price) {
        return Listing.builder()
                .id(id)
                .userId(userId)
                .price(price)
                .listingType(type)
                .createdAt(1700000000)
                .updatedAt(1700000100)
                .build();
    }

    @Test
    @DisplayName("Should return mapped listings when no user_id is given")
    void testGetAllListingsWithoutUserId() {
        Listing first = buildListing(2, 1, ListingType.rent, 5000);
        Listing second = buildListing(1, 2, ListingType.sale, 750000000);
        when(listingRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first, second)));

        GetListingResponse response = listingService.getAllListings(1, 10, null);

        assertTrue(response.isResult());
        assertEquals(2, response.getListings().size());

        assertEquals(2, response.getListings().get(0).getId());
        assertEquals(1, response.getListings().get(0).getUserId());
        assertEquals(ListingType.rent, response.getListings().get(0).getListingType());
        assertEquals(5000, response.getListings().get(0).getPrice());
        assertEquals(1700000000, response.getListings().get(0).getCreatedAt());
        assertEquals(1700000100, response.getListings().get(0).getUpdatedAt());

        assertEquals(1, response.getListings().get(1).getId());
        assertEquals(2, response.getListings().get(1).getUserId());
        assertEquals(ListingType.sale, response.getListings().get(1).getListingType());
        assertEquals(750000000, response.getListings().get(1).getPrice());

        verify(listingRepository).findAll(any(Pageable.class));
        verify(listingRepository, never()).findByUserId(any(), any());
    }

    @Test
    @DisplayName("Should filter listings by user_id when given")
    void testGetAllListingsWithUserId() {
        Listing own = buildListing(9, 7, ListingType.rent, 6000);
        when(listingRepository.findByUserId(eq(7), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(own)));

        GetListingResponse response = listingService.getAllListings(1, 10, "7");

        assertTrue(response.isResult());
        assertEquals(1, response.getListings().size());
        assertEquals(9, response.getListings().get(0).getId());
        assertEquals(7, response.getListings().get(0).getUserId());

        verify(listingRepository).findByUserId(eq(7), any(Pageable.class));
        verify(listingRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should default page number to 0 and page size to 10 when invalid values are given")
    void testGetAllListingsInvalidPaginationDefaults() {
        when(listingRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        GetListingResponse response = listingService.getAllListings(0, 0, null);

        assertNotNull(response);
        assertTrue(response.isResult());
        assertEquals(0, response.getListings().size());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(listingRepository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());

        Sort.Order order = pageable.getSort().getOrderFor("createdAt");
        assertNotNull(order);
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    @DisplayName("Should convert 1-based page number to 0-based page index")
    void testGetAllListingsPageNumConvertedToZeroBased() {
        when(listingRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        listingService.getAllListings(3, 5, null);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(listingRepository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertEquals(2, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
    }
}
