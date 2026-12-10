package com.irfan.mubasyir.demo.controller;

import com.irfan.mubasyir.demo.dto.GetListingResponse;
import com.irfan.mubasyir.demo.dto.ListingDto;
import com.irfan.mubasyir.demo.model.ListingType;
import com.irfan.mubasyir.demo.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Listing Controller getAllListings Unit Tests")
public class ListingControllerGetAllListingsTest {

    private MockMvc mockMvc;

    @Mock
    private ListingService listingService;

    @InjectMocks
    private ListingController listingController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(listingController).build();
    }

    private GetListingResponse sampleResponse() {
        ListingDto listingDto = ListingDto.builder()
                .id(10)
                .userId(3)
                .listingType(ListingType.sale)
                .price(750000000)
                .createdAt(1700000000)
                .updatedAt(1700000100)
                .build();

        return GetListingResponse.builder()
                .result(true)
                .listings(List.of(listingDto))
                .build();
    }

    @Test
    @DisplayName("Should get listings with default pagination params")
    void testGetAllListingsWithDefaultParams() throws Exception {
        when(listingService.getAllListings(1, 10, null)).thenReturn(sampleResponse());

        mockMvc.perform(get("/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings.length()", is(1)))
                .andExpect(jsonPath("$.listings[0].id", is(10)))
                .andExpect(jsonPath("$.listings[0].user_id", is(3)))
                .andExpect(jsonPath("$.listings[0].listing_type", is("sale")))
                .andExpect(jsonPath("$.listings[0].price", is(750000000)))
                .andExpect(jsonPath("$.listings[0].created_at", is(1700000000)))
                .andExpect(jsonPath("$.listings[0].updated_at", is(1700000100)))
                .andDo(print());

        verify(listingService).getAllListings(1, 10, null);
    }

    @Test
    @DisplayName("Should pass pagination params and user_id to the service")
    void testGetAllListingsWithCustomParams() throws Exception {
        when(listingService.getAllListings(2, 5, "7")).thenReturn(sampleResponse());

        mockMvc.perform(get("/listings")
                        .param("page_num", "2")
                        .param("page_size", "5")
                        .param("user_id", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings[0].id", is(10)))
                .andDo(print());

        verify(listingService).getAllListings(2, 5, "7");
    }
}
