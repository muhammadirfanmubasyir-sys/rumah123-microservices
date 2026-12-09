package com.irfan.mubasyir.demo.controller;

import com.irfan.mubasyir.demo.dto.CreateUserResponse;
import com.irfan.mubasyir.demo.dto.GetAllUserResponse;
import com.irfan.mubasyir.demo.dto.GetUserResponse;
import com.irfan.mubasyir.demo.dto.UserRequest;
import com.irfan.mubasyir.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CreateUserResponse createUser(@Valid @ModelAttribute UserRequest listingRequest) {
        log.debug("BEFORE createListing !!!");
        return userService.createUser(listingRequest);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public GetUserResponse isInStockBySkuCode(@PathVariable("id") String userId) {
        return userService.getUserById(userId);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetAllUserResponse getAllUsers(
            @RequestParam(name = "page_num", required = false, defaultValue = "1") int pageNum,
            @RequestParam(name = "page_size", required = false, defaultValue = "10") int pageSize
    ) {
        return userService.getAllUsers(pageNum, pageSize);
    }
}
