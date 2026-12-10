package com.irfan.mubasyir.demo.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("User Controller Integration Tests")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private Integer createUser(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", name))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.user.id").isNumber())
                .andExpect(jsonPath("$.user.name", is(name)))
                .andExpect(jsonPath("$.user.created_at").isNumber())
                .andExpect(jsonPath("$.user.updated_at").isNumber())
                .andReturn();

        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.user.id");
    }

    @Test
    @DisplayName("Should persist a new user and return it from GET /users/{id}")
    void testCreateUserAndRetrieveById() throws Exception {
        Integer id = createUser("Integration Test User");

        mockMvc.perform(get("/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.user.id", is(id)))
                .andExpect(jsonPath("$.user.name", is("Integration Test User")))
                .andExpect(jsonPath("$.user.created_at").isNumber())
                .andExpect(jsonPath("$.user.updated_at").isNumber())
                .andDo(print());
    }

    @Test
    @DisplayName("Should list users including the created one")
    void testGetAllUsersContainsCreatedUser() throws Exception {
        createUser("Unique Filter User XYZ");

        mockMvc.perform(get("/users").param("page_size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.users[?(@.name == 'Unique Filter User XYZ')]", hasSize(1)))
                .andDo(print());
    }

    @Test
    @DisplayName("Should paginate users")
    void testGetAllUsersPagination() throws Exception {
        createUser("Pagination User One");
        createUser("Pagination User Two");

        mockMvc.perform(get("/users").param("page_num", "1").param("page_size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.users.length()", is(1)))
                .andDo(print());

        mockMvc.perform(get("/users").param("page_num", "2").param("page_size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(true)))
                .andExpect(jsonPath("$.users.length()", is(1)))
                .andDo(print());
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when user is not found")
    void testGetUserByIdNotFound() throws Exception {
        mockMvc.perform(get("/users/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.title", is("User Not Found")))
                .andExpect(jsonPath("$.detail", is("User not found with ID: 999999")))
                .andDo(print());
    }

    @Test
    @DisplayName("Should reject create user with blank name")
    void testCreateUserBlankName() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.name", is("User name is required")))
                .andDo(print());
    }
}
