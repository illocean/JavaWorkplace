package com.myblog;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrashApiTests extends ApiTestSupport {

    private JsonNode findById(JsonNode array, int id) {
        for (JsonNode node : array) {
            if (node.get("id").asInt() == id) {
                return node;
            }
        }
        return null;
    }

    @Test
    void trashListsStartEmptyAndExcludeActiveRecords() throws Exception {
        mockMvc.perform(get("/api/trash/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/trash/blogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        int userId = createUser("Active User", uniqueEmail("active"), 1);
        int blogId = createBlog(userId, 1, "Active blog", "<p>Body</p>", List.of());
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/users")).andReturn()), userId)).isNull();
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/blogs")).andReturn()), blogId)).isNull();
    }

    @Test
    void softDeletedUserCanBeListedRestoredAndValidated() throws Exception {
        String email = uniqueEmail("trashuser");
        int id = createUser("Trash User", email, 1);

        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNoContent());

        JsonNode trashed = findById(readJson(mockMvc.perform(get("/api/trash/users"))
                .andExpect(status().isOk())
                .andReturn()), id);
        assertThat(trashed).isNotNull();
        assertThat(trashed.get("name").asText()).isEqualTo("Trash User");
        assertThat(trashed.get("email").asText()).isEqualTo(email);
        assertThat(trashed.get("deleted_at").isNull()).isFalse();

        mockMvc.perform(post("/api/trash/users/{id}/restore", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Trash User"))
                .andExpect(jsonPath("$.status_name").value("Active"));

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isOk());
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/users")).andReturn()), id)).isNull();

        mockMvc.perform(post("/api/trash/users/{id}/restore", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/trash/users/{id}/restore", 999999))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trash/users/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trash/users/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void softDeletedBlogCanBeListedRestoredAndShowsAuthorInTrash() throws Exception {
        int userId = createUser("Blog Owner", uniqueEmail("owner"), 1);
        String blogTitle = "Trash blog";
        int blogId = createBlog(userId, 2, blogTitle, "<p>Body</p>", List.of(1));

        mockMvc.perform(delete("/api/blogs/{id}", blogId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        JsonNode trashed = findById(readJson(mockMvc.perform(get("/api/trash/blogs"))
                .andExpect(status().isOk())
                .andReturn()), blogId);
        assertThat(trashed).isNotNull();
        assertThat(trashed.get("title").asText()).isEqualTo(blogTitle);
        assertThat(trashed.get("author_id").asInt()).isEqualTo(userId);
        assertThat(trashed.get("author_name").asText()).isEqualTo("Blog Owner");
        assertThat(trashed.get("deleted_at").isNull()).isFalse();

        mockMvc.perform(post("/api/trash/blogs/{id}/restore", blogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(blogId))
                .andExpect(jsonPath("$.title").value(blogTitle))
                .andExpect(jsonPath("$.author_name").value("Blog Owner"));

        mockMvc.perform(get("/api/blogs/{id}", blogId))
                .andExpect(status().isOk());
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/blogs")).andReturn()), blogId)).isNull();

        mockMvc.perform(post("/api/trash/blogs/{id}/restore", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/trash/blogs/{id}/restore", 999999))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trash/blogs/{id}", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trash/blogs/{id}", 999999))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/trash/users/{id}/restore", userId))
                .andExpect(status().isOk());
    }

    @Test
    void permanentDeleteUserRemovesBlogsCommentsAndFreesEmail() throws Exception {
        String emailA = uniqueEmail("perma");
        int userA = createUser("User A", emailA, 1);
        int userB = createUser("User B", uniqueEmail("permb"), 1);
        int blogA = createBlog(userA, 1, "A post", "<p>A</p>", List.of(1));
        int blogB = createBlog(userB, 1, "B post", "<p>B</p>", List.of(2));
        int commentByBOnA = createComment(blogA, userB, "B on A");
        int commentByAOnB = createComment(blogB, userA, "A on B");
        int commentByAOnA = createComment(blogA, userA, "A on A");

        mockMvc.perform(delete("/api/users/{id}", userA))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/trash/users/{id}", userA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userA))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/blogs/{id}", blogA))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/blogs/{id}/comments", blogA))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/blogs/{id}", blogB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author_id").value(userB));
        mockMvc.perform(get("/api/blogs/{id}/comments", blogB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(delete("/api/comments/{id}", commentByBOnA))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/comments/{id}", commentByAOnB))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/comments/{id}", commentByAOnA))
                .andExpect(status().isNotFound());

        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/users")).andReturn()), userA)).isNull();
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/blogs")).andReturn()), blogA)).isNull();
        mockMvc.perform(get("/api/users/{id}", userB))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/trash/users/{id}", userA))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody("Reused Email", emailA, 1).toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(emailA));
    }

    @Test
    void permanentDeleteBlogRemovesCommentsAndTagLinks() throws Exception {
        int userId = createUser("Blog Deleter", uniqueEmail("deleter"), 1);
        String title = "Delete me forever";
        int blogId = createBlog(userId, 1, title, "<p>Body</p>", List.of(1, 2));
        int commentId = createComment(blogId, userId, "Comment on doomed blog");

        mockMvc.perform(delete("/api/blogs/{id}", blogId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/trash/blogs/{id}", blogId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/blogs/{id}", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trash/blogs/{id}", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/comments/{id}", commentId))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/blogs/{id}/comments", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/blogs").param("tag_id", "1").param("q", title))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(0));
        assertThat(findById(readJson(mockMvc.perform(get("/api/trash/blogs")).andReturn()), blogId)).isNull();
        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk());
    }
}
