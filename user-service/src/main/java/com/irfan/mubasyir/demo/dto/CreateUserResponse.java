package com.irfan.mubasyir.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CreateUserResponse {
    private boolean result;
    private UserDto user;
}
