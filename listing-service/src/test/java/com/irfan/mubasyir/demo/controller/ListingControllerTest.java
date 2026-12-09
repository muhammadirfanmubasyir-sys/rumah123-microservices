package com.irfan.mubasyir.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.irfan.mubasyir.demo.dto.CreateListingResponse;
import com.irfan.mubasyir.demo.dto.ListingDto;
import com.irfan.mubasyir.demo.dto.ListingRequest;
import com.irfan.mubasyir.demo.model.ListingType;
import com.irfan.mubasyir.demo.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Listing Controller Unit Tests")
public class ListingControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ListingService listingService;

    @InjectMocks
    private ListingController userController;

    private ListingRequest listingRequest;
    private ListingDto listingDto;
    private CreateListingResponse expectedResponse;

    private String userName = "Muhammad Irfan Mubasyir";
    private Integer saikiInMS = 1796802151;
    private Integer price = 4000;
    private Integer userId = 1;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        listingRequest = ListingRequest.builder()
                .userId(userId)
                .listingType(ListingType.rent)
                .price(price)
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
    @DisplayName("Should create listing and return HTTP 201")
    void testCreateListingSuccess() throws Exception {
        when(listingService.createListing(any(ListingRequest.class)))
                .thenReturn(expectedResponse);

        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                        .param("user_id", String.valueOf(userId))
                        .param("listing_type", ListingType.rent.name())
                        .param("price", String.valueOf(price))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.listing.id", is(1)))
                .andExpect(jsonPath("$.listing.user_id", is(userId)))
                .andExpect(jsonPath("$.listing.listing_type", is(ListingType.rent.name())))
                .andExpect(jsonPath("$.listing.price", is(price)))
                .andExpect(jsonPath("$.listing.created_at", is(saikiInMS)))
                .andExpect(jsonPath("$.listing.updated_at", is(saikiInMS)))
                .andDo(print());

        verify(listingService).createListing(any(ListingRequest.class));
    }
}

