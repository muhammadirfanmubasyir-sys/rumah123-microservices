package com.irfan.mubasyir.demo.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Listing Controller Integration Tests")
class ListingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final int USER_A = 900001;
    private static final int USER_B = 900002;
    private static final int USER_C = 900003;

    private void createListing(int userId, String listingType, int price) throws Exception {
        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("user_id", String.valueOf(userId))
                        .param("listing_type", listingType)
                        .param("price", String.valueOf(price)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should persist a new listing and return it from GET /listings")
    void testCreateListingAndRetrieveIt() throws Exception {
        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("user_id", String.valueOf(USER_A))
                        .param("listing_type", "rent")
                        .param("price", "5000"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listing.id").isNumber())
                .andExpect(jsonPath("$.listing.user_id", is(USER_A)))
                .andExpect(jsonPath("$.listing.listing_type", is("rent")))
                .andExpect(jsonPath("$.listing.price", is(5000)))
                .andExpect(jsonPath("$.listing.created_at").isNumber())
                .andExpect(jsonPath("$.listing.updated_at").isNumber())
                .andDo(print());

        mockMvc.perform(get("/listings").param("user_id", String.valueOf(USER_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings").isNotEmpty())
                .andExpect(jsonPath("$.listings[*].user_id", everyItem(is(USER_A))))
                .andDo(print());
    }

    @Test
    @DisplayName("Should only return listings belonging to the given user_id")
    void testGetListingsFilteredByUserId() throws Exception {
        createListing(USER_B, "rent", 6000);
        createListing(USER_B, "sale", 750000000);

        mockMvc.perform(get("/listings").param("user_id", String.valueOf(USER_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings.length()", is(2)))
                .andExpect(jsonPath("$.listings[*].user_id", everyItem(is(USER_B))))
                .andDo(print());
    }

    @Test
    @DisplayName("Should paginate listings filtered by user_id")
    void testGetListingsPagination() throws Exception {
        createListing(USER_C, "rent", 1000);
        createListing(USER_C, "sale", 2000);
        createListing(USER_C, "rent", 3000);

        mockMvc.perform(get("/listings")
                        .param("user_id", String.valueOf(USER_C))
                        .param("page_num", "1")
                        .param("page_size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings.length()", is(2)))
                .andExpect(jsonPath("$.listings[*].user_id", everyItem(is(USER_C))))
                .andDo(print());

        mockMvc.perform(get("/listings")
                        .param("user_id", String.valueOf(USER_C))
                        .param("page_num", "2")
                        .param("page_size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.listings.length()", is(1)))
                .andExpect(jsonPath("$.listings[*].user_id", everyItem(is(USER_C))))
                .andDo(print());
    }

    @Test
    @DisplayName("Should reject create listing without price")
    void testCreateListingMissingPrice() throws Exception {
        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("user_id", String.valueOf(USER_A))
                        .param("listing_type", "rent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.price", is("Price is required")))
                .andDo(print());
    }

    @Test
    @DisplayName("Should reject create listing with negative price")
    void testCreateListingNegativePrice() throws Exception {
        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("user_id", String.valueOf(USER_A))
                        .param("listing_type", "rent")
                        .param("price", "-100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.price", is("Price must be greater than zero")))
                .andDo(print());
    }

    @Test
    @DisplayName("Should reject create listing with invalid listing_type")
    void testCreateListingInvalidListingType() throws Exception {
        mockMvc.perform(post("/listings")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("user_id", String.valueOf(USER_A))
                        .param("listing_type", "bogus")
                        .param("price", "5000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.listing_type",
                        is("Invalid value 'bogus'. Allowed values: [rent, sale]")))
                .andDo(print());
    }
}
