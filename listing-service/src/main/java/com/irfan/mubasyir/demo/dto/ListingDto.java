package com.irfan.mubasyir.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.irfan.mubasyir.demo.model.ListingType;
import lombok.*;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data

public class ListingDto {
    @JsonProperty("id")
    private Integer id;

    @JsonProperty("user_id")
    private Integer userId;

    @JsonProperty("listing_type")
    private ListingType listingType;

    @JsonProperty("price")
    private Integer price;

    @JsonProperty("created_at")
    private Integer createdAt;

    @JsonProperty("updated_at")
    private Integer updatedAt;

}