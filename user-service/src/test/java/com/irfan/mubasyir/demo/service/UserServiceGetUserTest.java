package com.irfan.mubasyir.demo.service;

import com.irfan.mubasyir.demo.dto.GetAllUserResponse;
import com.irfan.mubasyir.demo.dto.GetUserResponse;
import com.irfan.mubasyir.demo.exception.UserNotFoundException;
import com.irfan.mubasyir.demo.model.User;
import com.irfan.mubasyir.demo.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Service getAllUsers and getUserById Unit Tests")
public class UserServiceGetUserTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User buildUser(Integer id, String name) {
        return User.builder()
                .id(id)
                .name(name)
                .createdAt(1700000000)
                .updatedAt(1700000100)
                .build();
    }

    @Test
    @DisplayName("Should return mapped users from getAllUsers")
    void testGetAllUsersSuccess() {
        User first = buildUser(1, "Muhammad Irfan Mubasyir");
        User second = buildUser(2, "Lorel Ipsum");
        when(userRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first, second)));

        GetAllUserResponse response = userService.getAllUsers(1, 10);

        assertTrue(response.isResult());
        assertEquals(2, response.getUsers().size());

        assertEquals(1, response.getUsers().get(0).getId());
        assertEquals("Muhammad Irfan Mubasyir", response.getUsers().get(0).getName());
        assertEquals(1700000000, response.getUsers().get(0).getCreatedAt());
        assertEquals(1700000100, response.getUsers().get(0).getUpdatedAt());

        assertEquals(2, response.getUsers().get(1).getId());
        assertEquals("Lorel Ipsum", response.getUsers().get(1).getName());

        verify(userRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should default page number to 0 and page size to 10 when invalid values are given")
    void testGetAllUsersInvalidPaginationDefaults() {
        when(userRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        GetAllUserResponse response = userService.getAllUsers(0, -1);

        assertNotNull(response);
        assertTrue(response.isResult());
        assertEquals(0, response.getUsers().size());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());

        Sort.Order order = pageable.getSort().getOrderFor("createdAt");
        assertNotNull(order);
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    @DisplayName("Should convert 1-based page number to 0-based page index")
    void testGetAllUsersPageNumConvertedToZeroBased() {
        when(userRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getAllUsers(3, 5);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertEquals(2, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
    }

    @Test
    @DisplayName("Should return mapped user from getUserById")
    void testGetUserByIdSuccess() {
        User found = buildUser(5, "Lorel Ipsum");
        when(userRepository.findById(5)).thenReturn(Optional.of(found));

        GetUserResponse response = userService.getUserById("5");

        assertTrue(response.isResult());
        assertEquals(5, response.getUser().getId());
        assertEquals("Lorel Ipsum", response.getUser().getName());
        assertEquals(1700000000, response.getUser().getCreatedAt());
        assertEquals(1700000100, response.getUser().getUpdatedAt());

        verify(userRepository).findById(5);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user does not exist")
    void testGetUserByIdNotFound() {
        when(userRepository.findById(999)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById("999")
        );

        assertEquals("User not found with ID: 999", exception.getMessage());
        verify(userRepository).findById(999);
    }
}
