package com.irfan.mubasyir.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class GetUserResponse {
    private boolean result;
    private UserDto user;
}
