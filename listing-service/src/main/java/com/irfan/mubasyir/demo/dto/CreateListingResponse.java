package com.irfan.mubasyir.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CreateListingResponse {
    private boolean result;
    private ListingDto listing;
}
