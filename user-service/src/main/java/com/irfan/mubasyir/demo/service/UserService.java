package com.irfan.mubasyir.demo.service;

import com.irfan.mubasyir.demo.dto.*;
import com.irfan.mubasyir.demo.exception.UserNotFoundException;
import com.irfan.mubasyir.demo.model.User;
import com.irfan.mubasyir.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    private final UserRepository userRepository;

    public CreateUserResponse createUser(UserRequest userRequest) {
        Integer saiki = (int) Instant.now().getEpochSecond();

        User listing = User.builder()
                .name(userRequest.getName())
                .createdAt(saiki)
                .updatedAt(saiki)
                .build();

        User newUser = userRepository.save(listing);
        log.debug("NEW USER IS CREATED SUCCESSFULLY, ID = " +  newUser.getId());

        UserDto userDto =   UserDto.builder()
                .id(newUser.getId())
                .name(newUser.getName())
                .createdAt(newUser.getCreatedAt())
                .updatedAt(newUser.getUpdatedAt())
                .build();

        return CreateUserResponse.builder()
                .result(true)
                .user(userDto)
                .build();
    }

    public GetAllUserResponse getAllUsers(int pageNum, int pageSize) {
        // Create Pageable instance (Note: Page indices are 0-based)
        Sort sort = Sort.by("createdAt").descending();
        if (pageNum >= 1) pageNum -= 1;
        else pageNum = 0;

        if (pageSize <= 0) pageSize = 10;

        Pageable pageable = PageRequest.of(pageNum, pageSize, sort);

        Page<User> pageOfUser;
        pageOfUser = userRepository.findAll(pageable);
        log.debug("userRepository.findAll called");

        List<UserDto> objUserDto = pageOfUser
                        .stream()
                        .map(user -> new UserDto(user.getId(), user.getName(),  user.getCreatedAt(), user.getUpdatedAt()))
                        .toList();

        return GetAllUserResponse.builder()
                .result(true)
                .users(objUserDto)
                .build();
    }

    public GetUserResponse getUserById(String userId) {
        User extUser =  userRepository.findById(Integer.valueOf(userId))
                          .orElseThrow(() -> new UserNotFoundException(userId));

        UserDto userDto =   UserDto.builder()
                .id(extUser.getId())
                .name(extUser.getName())
                .createdAt(extUser.getCreatedAt())
                .updatedAt(extUser.getUpdatedAt())
                .build();


        return GetUserResponse.builder()
                .result(true)
                .user(userDto)
                .build();
    }
}
