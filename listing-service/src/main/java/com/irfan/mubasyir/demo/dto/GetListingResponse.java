package com.irfan.mubasyir.demo.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class GetListingResponse {
    private boolean result;
    private List<ListingDto> listings;
}
