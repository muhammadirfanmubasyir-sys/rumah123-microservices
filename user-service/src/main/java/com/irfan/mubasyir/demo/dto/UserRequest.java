package com.irfan.mubasyir.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.web.bind.annotation.BindParam;

@Getter
@Setter
@AllArgsConstructor
@Builder
@Data
public class UserRequest {

    @BindParam("name")
    @NotBlank(message = "User name is required")
    private String name;

}
