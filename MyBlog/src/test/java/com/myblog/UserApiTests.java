package com.myblog;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserApiTests extends ApiTestSupport {

    @Test
    void createReadUpdateUser() throws Exception {
        String email = uniqueEmail("alice");
        MvcResult created = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Alice", email, 1).toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.status_id").value(1))
                .andExpect(jsonPath("$.status_name").value("Active"))
                .andExpect(jsonPath("$.blog_count").value(0))
                .andReturn();
        int id = readJson(created).get("id").asInt();

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.status_name").value("Active"));

        mockMvc.perform(put("/api/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Alice Brown", email, 2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Brown"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.status_id").value(2))
                .andExpect(jsonPath("$.status_name").value("Inactive"));

        mockMvc.perform(put("/api/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Alice Brown", email, null).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status_id").value(nullValue()))
                .andExpect(jsonPath("$.status_name").value(nullValue()));
    }

    @Test
    void validationErrorsReturnMessagesPerField() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Bob", "not-an-email", null).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.name").doesNotExist());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Bob", uniqueEmail("bob"), 999999).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status_id").value("Status not found"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"email\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void duplicateEmailReturnsConflictAndUpdateIgnoresOwnEmail() throws Exception {
        String email1 = uniqueEmail("first");
        String email2 = uniqueEmail("second");
        int u1 = createUser("First", email1, 1);
        createUser("Second", email2, 2);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Copy", email1, 1).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.email").exists());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Copy", email1.toUpperCase(), 1).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.email").exists());

        mockMvc.perform(put("/api/users/{id}", u1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("First Edited", email1, 1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("First Edited"));

        mockMvc.perform(put("/api/users/{id}", u1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("First Edited", email2, 1).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void missingUserReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));

        mockMvc.perform(put("/api/users/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Nobody", uniqueEmail("nobody"), null).toString()))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/users/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void softDeleteHidesUserAndKeepsEmailReserved() throws Exception {
        String email = uniqueEmail("soft");
        int id = createUser("Soft User", email, 1);

        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Ghost", email, 1).toString()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/users").param("q", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(0))
                .andExpect(jsonPath("$.items", hasSize(0)));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Again", email, 1).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.email").exists());

        MvcResult options = mockMvc.perform(get("/api/users/options"))
                .andExpect(status().isOk())
                .andReturn();
        for (JsonNode option : readJson(options)) {
            assertThat(option.get("id").asInt()).isNotEqualTo(id);
        }
    }

    @Test
    void listSupportsSearchFilterAndPagination() throws Exception {
        int inactiveCount = 0;
        int zaraId = -1;
        for (int i = 1; i <= 12; i++) {
            String name = String.format("User %02d", i);
            String email = String.format("user%02d-%d@example.com", i, System.nanoTime());
            Integer status = (i % 2 == 0) ? 2 : 1;
            if (i == 7) {
                name = "Zara Unique";
            }
            int id = createUser(name, email, status);
            if (i == 7) {
                zaraId = id;
            }
            if (status == 2) {
                inactiveCount++;
            }
        }

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.total_items").value(12))
                .andExpect(jsonPath("$.total_pages").value(2))
                .andExpect(jsonPath("$.items", hasSize(10)));

        mockMvc.perform(get("/api/users").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.total_items").value(12))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/users").param("q", "zara"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].id").value(zaraId))
                .andExpect(jsonPath("$.items[0].name").value("Zara Unique"));

        mockMvc.perform(get("/api/users").param("status_id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(inactiveCount));

        mockMvc.perform(get("/api/users").param("status_id", "1").param("q", "user 1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].name").value("User 11"));

        mockMvc.perform(get("/api/users").param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1));

        mockMvc.perform(get("/api/statuses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Active"))
                .andExpect(jsonPath("$[1].name").value("Inactive"));

        String email = "findme-" + System.nanoTime() + "@example.com";
        int foundId = createUser("Searchable Person", email, null);
        mockMvc.perform(get("/api/users").param("q", "FINDME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].id").value(foundId))
                .andExpect(jsonPath("$.items[0].status_name").value(nullValue()));
    }
}
