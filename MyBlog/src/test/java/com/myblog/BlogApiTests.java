package com.myblog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BlogApiTests extends ApiTestSupport {

    @Test
    void createBlogSanitizesHtmlAndReturnsTags() throws Exception {
        int userId = createUser("Author One", uniqueEmail("author"), 1);
        String dangerous = "<p>Hello <strong>world</strong> and <em>friends</em></p>"
                + "<script>alert('xss')</script>"
                + "<p onclick=\"steal()\">Click <a href=\"javascript:alert(1)\">bad</a> "
                + "<a href=\"https://example.com\" target=\"_blank\">good</a></p>"
                + "<ul><li>One</li></ul><blockquote>Quote</blockquote>";
        ObjectNode body = blogBody(userId, 1, "My first post", "A short summary", dangerous, List.of(1, 2, 2));

        MvcResult created = mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("My first post"))
                .andExpect(jsonPath("$.description").value("A short summary"))
                .andExpect(jsonPath("$.author_id").value(userId))
                .andExpect(jsonPath("$.author_name").value("Author One"))
                .andExpect(jsonPath("$.category_id").value(1))
                .andExpect(jsonPath("$.category_name").value("Technology"))
                .andExpect(jsonPath("$.tags", hasSize(2)))
                .andExpect(jsonPath("$.created_at").exists())
                .andReturn();
        JsonNode json = readJson(created);
        int blogId = json.get("id").asInt();
        String storedBody = json.get("body").asText();
        assertThat(storedBody)
                .contains("<strong>world</strong>")
                .contains("<em>friends</em>")
                .contains("href=\"https://example.com\"")
                .contains("<blockquote>")
                .contains("<ul>")
                .doesNotContain("script")
                .doesNotContain("alert")
                .doesNotContain("onclick")
                .doesNotContain("javascript:");

        List<String> tagNames = new ArrayList<>();
        json.get("tags").forEach(tag -> tagNames.add(tag.get("name").asText()));
        assertThat(tagNames).containsExactlyInAnyOrder("Java", "Spring Boot");

        mockMvc.perform(get("/api/blogs/{id}", blogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("My first post"))
                .andExpect(jsonPath("$.tags", hasSize(2)));
    }

    @Test
    void createBlogValidatesFields() throws Exception {
        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.user_id").exists())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.body").exists());

        int userId = createUser("Validator", uniqueEmail("validator"), 1);

        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(999999, 1, "Title", "Desc", "<p>Body</p>", List.of()).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.user_id").value("Author not found"));

        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, 999999, "Title", "Desc", "<p>Body</p>", List.of(999999)).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category_id").value("Category not found"))
                .andExpect(jsonPath("$.errors.tag_ids").exists());

        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, null, "Title", "Desc", "<p><br></p>", List.of()).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.body").value("Body is required"));

        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, null, "x".repeat(256), "d".repeat(256), "<p>ok</p>", List.of()).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.description").exists());

        int trashedAuthor = createUser("Trashed Author", uniqueEmail("trashed-author"), 1);
        mockMvc.perform(delete("/api/users/{id}", trashedAuthor))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(trashedAuthor, null, "No author", null, "<p>body</p>", List.of()).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.user_id").value("Author not found"));
    }

    @Test
    void updateReplacesTagsAndReturnsNotFoundForMissingBlog() throws Exception {
        int userId = createUser("Updater", uniqueEmail("updater"), 1);
        int blogId = createBlog(userId, 1, "Before", "<p>Before body</p>", List.of(1, 2));

        mockMvc.perform(put("/api/blogs/{id}", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, 2, "After", "New description", "<p>After <b>body</b></p>", List.of(3)).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("After"))
                .andExpect(jsonPath("$.category_id").value(2))
                .andExpect(jsonPath("$.description").value("New description"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0].name").value("MyBatis"));

        mockMvc.perform(put("/api/blogs/{id}", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, null, "After", null, "<p>No tags</p>", List.of()).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags", hasSize(0)))
                .andExpect(jsonPath("$.category_id").value(nullValue()))
                .andExpect(jsonPath("$.category_name").value(nullValue()));

        mockMvc.perform(put("/api/blogs/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, null, "Missing", null, "<p>x</p>", List.of()).toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Blog not found"));

        mockMvc.perform(get("/api/blogs/{id}", 999999))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/blogs/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void softDeleteHidesBlogFromListsAndDetail() throws Exception {
        int userId = createUser("Blogger", uniqueEmail("blogger"), 1);
        int blogId = createBlog(userId, 1, "Soon deleted post", "<p>Body</p>", List.of(1));

        mockMvc.perform(delete("/api/blogs/{id}", blogId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/blogs/{id}", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/blogs/{id}", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/blogs/{id}", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, 1, "Edit deleted", null, "<p>x</p>", List.of()).toString()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/blogs").param("q", "Soon deleted post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(0))
                .andExpect(jsonPath("$.items", hasSize(0)));

        mockMvc.perform(get("/api/blogs/{id}/comments", blogId))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/blogs/{id}/comments", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_id\":" + userId + ",\"body\":\"hello\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listFiltersAndPaginatesNinePerPage() throws Exception {
        int author1 = createUser("Prolific Author", uniqueEmail("prolific"), 1);
        int author2 = createUser("Second Author", uniqueEmail("second"), 1);
        int firstBlogId = -1;
        for (int i = 1; i <= 10; i++) {
            String title = String.format("Post %02d", i);
            if (i == 4) {
                title = "Special Guide";
            }
            Integer category = (i % 2 == 0) ? 1 : 2;
            List<Integer> tags = (i == 10) ? List.of(1, 5) : List.of(1);
            int id = createBlog(author1, category, title, "<p>Body " + i + "</p>", tags);
            if (i == 1) {
                firstBlogId = id;
            }
        }
        int otherBlogId = createBlog(author2, null, "Other Author Post", "<p>Other</p>", List.of());

        mockMvc.perform(get("/api/blogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.total_items").value(11))
                .andExpect(jsonPath("$.total_pages").value(2))
                .andExpect(jsonPath("$.items", hasSize(9)))
                .andExpect(jsonPath("$.items[0].id").value(otherBlogId))
                .andExpect(jsonPath("$.items[0].author_name").value("Second Author"))
                .andExpect(jsonPath("$.items[0].category_id").value(nullValue()))
                .andExpect(jsonPath("$.items[8].id").value(firstBlogId + 2));

        mockMvc.perform(get("/api/blogs").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.total_items").value(11))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].title").value("Post 02"))
                .andExpect(jsonPath("$.items[1].title").value("Post 01"));

        mockMvc.perform(get("/api/blogs").param("author_id", String.valueOf(author1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(10))
                .andExpect(jsonPath("$.total_pages").value(2));

        mockMvc.perform(get("/api/blogs").param("author_id", String.valueOf(author2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Other Author Post"))
                .andExpect(jsonPath("$.items[0].category_id").value(nullValue()))
                .andExpect(jsonPath("$.items[0].category_name").value(nullValue()));

        mockMvc.perform(get("/api/blogs").param("category_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(5));

        mockMvc.perform(get("/api/blogs").param("tag_id", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Post 10"));

        mockMvc.perform(get("/api/blogs").param("q", "special"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Special Guide"));

        mockMvc.perform(get("/api/blogs")
                        .param("author_id", String.valueOf(author1))
                        .param("category_id", "1")
                        .param("q", "post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(4));

        MvcResult categories = mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andReturn();
        List<String> categoryNames = new ArrayList<>();
        readJson(categories).forEach(node -> categoryNames.add(node.get("name").asText()));
        assertThat(categoryNames).contains("Technology", "Lifestyle", "Travel", "Food", "Education");

        MvcResult tags = mockMvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andReturn();
        List<String> tagNames = new ArrayList<>();
        readJson(tags).forEach(node -> tagNames.add(node.get("name").asText()));
        assertThat(tagNames).contains("Java", "Spring Boot", "MyBatis");
    }

    @Test
    void blogCountExcludesDeletedBlogs() throws Exception {
        int userId = createUser("Counter", uniqueEmail("counter"), 1);
        createBlog(userId, null, "Counted one", "<p>1</p>", List.of());
        int second = createBlog(userId, null, "Counted two", "<p>2</p>", List.of());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blog_count").value(2));

        mockMvc.perform(delete("/api/blogs/{id}", second))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blog_count").value(1));

        mockMvc.perform(get("/api/users").param("q", "Counter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(userId))
                .andExpect(jsonPath("$.items[0].blog_count").value(1));
    }

    @Test
    void authorNameStillShownWhenAuthorIsInTrash() throws Exception {
        int userId = createUser("Ghost Author", uniqueEmail("ghost"), 1);
        int blogId = createBlog(userId, 1, "Orphaned post", "<p>Still here</p>", List.of(1));

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/blogs/{id}", blogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author_name").value("Ghost Author"));

        mockMvc.perform(get("/api/blogs").param("q", "Orphaned"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(1))
                .andExpect(jsonPath("$.items[0].author_name").value("Ghost Author"));
    }

    @Test
    void commentsFlowValidationAndOrder() throws Exception {
        int authorId = createUser("Comment Tester", uniqueEmail("commenter"), 1);
        int otherId = createUser("Other Commenter", uniqueEmail("other"), 2);
        int blogId = createBlog(authorId, 1, "Commentable", "<p>Body</p>", List.of());
        int firstComment = createComment(blogId, authorId, "First comment");
        int secondComment = createComment(blogId, otherId, "Second comment");

        mockMvc.perform(get("/api/blogs/{id}/comments", blogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(secondComment))
                .andExpect(jsonPath("$[0].blog_id").value(blogId))
                .andExpect(jsonPath("$[0].user_id").value(otherId))
                .andExpect(jsonPath("$[0].user_name").value("Other Commenter"))
                .andExpect(jsonPath("$[0].body").value("Second comment"))
                .andExpect(jsonPath("$[0].created_at").exists())
                .andExpect(jsonPath("$[1].id").value(firstComment));

        mockMvc.perform(post("/api/blogs/{id}/comments", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.user_id").exists())
                .andExpect(jsonPath("$.errors.body").exists());

        mockMvc.perform(post("/api/blogs/{id}/comments", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_id\":999999,\"body\":\"Hello\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.user_id").value("Commenter not found"));

        mockMvc.perform(post("/api/blogs/{id}/comments", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_id\":" + authorId + ",\"body\":\"" + "a".repeat(1001) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.body").exists());

        mockMvc.perform(post("/api/blogs/{id}/comments", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user_id\":" + authorId + ",\"body\":\"Hello\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/blogs/{id}/comments", 999999))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/comments/{id}", secondComment))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/comments/{id}", secondComment))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/comments/{id}", 999999))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/blogs/{id}/comments", blogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(firstComment));
    }
}
