package com.irfan.mubasyir.demo.dto;

import com.irfan.mubasyir.demo.model.ListingType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.springframework.web.bind.annotation.BindParam;

@Getter
@Setter
@AllArgsConstructor
@Builder
@Data
public class ListingRequest {

    @BindParam("user_id")
    @NotNull(message = "User id is required")
    private Integer userId;

    @BindParam("listing_type")
    @NotNull(message = "Listing type is required (rent or sale)")
    private ListingType listingType;

    @BindParam("price")
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    private Integer price;


}
