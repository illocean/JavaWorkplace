package com.myblog;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UiPagesTests extends ApiTestSupport {

    private String html(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private int countOccurrences(String text, String token) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(token, index)) >= 0) {
            count++;
            index += token.length();
        }
        return count;
    }

    @Test
    void homeRedirectsAndEmptyPagesRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        String usersPage = html(mockMvc.perform(get("/users")).andExpect(status().isOk()).andReturn());
        assertThat(usersPage)
                .contains("No users found")
                .contains("Add user")
                .contains("All statuses")
                .contains("href=\"/trash\"")
                .contains("/js/app.js")
                .contains("/css/app.css");

        String flashed = html(mockMvc.perform(get("/users").param("flash", "User saved"))
                .andExpect(status().isOk()).andReturn());
        assertThat(flashed).contains("User saved");

        String blogsPage = html(mockMvc.perform(get("/blogs")).andExpect(status().isOk()).andReturn());
        assertThat(blogsPage).contains("No blogs found").contains("New blog");

        String trashPage = html(mockMvc.perform(get("/trash")).andExpect(status().isOk()).andReturn());
        assertThat(trashPage).contains("No users in Trash").contains("No blogs in Trash");
    }

    @Test
    void usersPageShowsRowsStatusBadgesAndActions() throws Exception {
        String emailActive = uniqueEmail("active");
        createUser("Active Person", emailActive, 1);
        createUser("Inactive Person", uniqueEmail("inactive"), 2);
        createUser("No Status Person", uniqueEmail("nostatus"), null);
        int blogOwner = createUser("Blog Owner", uniqueEmail("owner"), 1);
        createBlog(blogOwner, 1, "One", "<p>1</p>", List.of());
        createBlog(blogOwner, 1, "Two", "<p>2</p>", List.of());

        String page = html(mockMvc.perform(get("/users")).andExpect(status().isOk()).andReturn());
        assertThat(page)
                .contains("Active Person")
                .contains(emailActive)
                .contains("Inactive Person")
                .contains("No Status Person")
                .contains("No status")
                .contains("badge-active")
                .contains("badge-neutral")
                .contains("2 posts")
                .contains("Edit")
                .contains("Delete")
                .contains("id=\"deleteDialog\"")
                .contains("data-delete-mode=\"soft\"")
                .contains("data-delete-type=\"user\"");

        String filtered = html(mockMvc.perform(get("/users").param("q", "active").param("status_id", "1"))
                .andExpect(status().isOk()).andReturn());
        assertThat(filtered)
                .contains("Active Person")
                .doesNotContain("Inactive Person")
                .doesNotContain("No Status Person");
    }

    @Test
    void userFormsRenderCreateAndEditModes() throws Exception {
        String newPage = html(mockMvc.perform(get("/users/new")).andExpect(status().isOk()).andReturn());
        assertThat(newPage)
                .contains("Add user")
                .contains("Save user")
                .contains("No status")
                .contains("Cancel")
                .contains("value=\"1\"")
                .contains("Active")
                .contains("Inactive")
                .contains("data-form-kind=\"user\"")
                .contains("data-method=\"POST\"")
                .contains("data-url=\"/api/users\"")
                .contains("href=\"/users\"");

        int id = createUser("Edit Me", uniqueEmail("editme"), 2);
        String editPage = html(mockMvc.perform(get("/users/{id}/edit", id)).andExpect(status().isOk()).andReturn());
        assertThat(editPage)
                .contains("Edit user")
                .contains("Save changes")
                .contains("Edit Me")
                .contains("selected=\"selected\"")
                .contains("data-method=\"PUT\"")
                .contains("data-url=\"/api/users/" + id + "\"");

        mockMvc.perform(get("/users/{id}/edit", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void blogsPageRendersCardsAndTagFilter() throws Exception {
        int userId = createUser("Card Author", uniqueEmail("card"), 1);
        String longDescription = "This is a deliberately long description that should be shortened on the blog card because it keeps going and going and going far past ninety characters.";
        mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, 1, "First Card Title", longDescription, "<p>Body</p>", List.of(1)).toString()))
                .andExpect(status().isCreated());
        createBlog(userId, 2, "Second Card Title", "<p>Body</p>", List.of(2));

        String page = html(mockMvc.perform(get("/blogs")).andExpect(status().isOk()).andReturn());
        assertThat(page)
                .contains("First Card Title")
                .contains("Second Card Title")
                .contains("Card Author")
                .contains("Technology")
                .contains("Lifestyle")
                .contains("Edit")
                .contains("Delete")
                .contains("id=\"deleteDialog\"")
                .contains("data-delete-type=\"blog\"")
                .contains("\u2026")
                .doesNotContain("far past ninety characters")
                .doesNotContain(">Java<")
                .doesNotContain("MyBatis");

        String tagged = html(mockMvc.perform(get("/blogs").param("tag_id", "1"))
                .andExpect(status().isOk()).andReturn());
        assertThat(tagged)
                .contains("First Card Title")
                .doesNotContain("Second Card Title")
                .contains("Filtered by tag")
                .contains("Java")
                .contains("Clear tag filter");
    }

    @Test
    void blogsPagePaginatesNineCardsAndKeepsFiltersInPageLinks() throws Exception {
        int userId = createUser("Pager Author", uniqueEmail("pager"), 1);
        for (int i = 1; i <= 10; i++) {
            createBlog(userId, 1, String.format("Paged Post %02d", i), "<p>Body</p>", List.of(1));
        }

        String first = html(mockMvc.perform(get("/blogs").param("author_id", String.valueOf(userId)))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(countOccurrences(first, "class=\"card blog-card\"")).isEqualTo(9);
        assertThat(first).contains("page=2").contains("author_id=" + userId);

        String second = html(mockMvc.perform(get("/blogs")
                        .param("author_id", String.valueOf(userId))
                        .param("page", "2"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(countOccurrences(second, "class=\"card blog-card\"")).isEqualTo(1);
        assertThat(second).contains("Paged Post 01").doesNotContain("Paged Post 10");
    }

    @Test
    void blogFormsRenderEditorToolbarAndSavedContent() throws Exception {
        int userId = createUser("Writer", uniqueEmail("writer"), 1);
        String newPage = html(mockMvc.perform(get("/blogs/new")).andExpect(status().isOk()).andReturn());
        assertThat(newPage)
                .contains("Create blog")
                .contains("Publish blog")
                .contains("No category")
                .contains("Select an author")
                .contains("Writer")
                .contains("id=\"editorArea\"")
                .contains("data-form-kind=\"blog\"")
                .contains("data-method=\"POST\"")
                .contains("data-url=\"/api/blogs\"")
                .contains("data-cmd=\"bold\"")
                .contains("data-cmd=\"italic\"")
                .contains("data-cmd=\"strikeThrough\"")
                .contains("data-cmd=\"link\"")
                .contains("data-cmd=\"heading\"")
                .contains("data-cmd=\"quote\"")
                .contains("data-cmd=\"insertUnorderedList\"")
                .contains("data-cmd=\"insertOrderedList\"")
                .contains("data-cmd=\"undo\"")
                .contains("data-cmd=\"redo\"")
                .contains("name=\"tag_ids\"")
                .contains("Java");

        int blogId = createBlog(userId, 1, "Editable post", "<p>Saved <b>body</b></p>", List.of(3));
        String editPage = html(mockMvc.perform(get("/blogs/{id}/edit", blogId)).andExpect(status().isOk()).andReturn());
        assertThat(editPage)
                .contains("Edit blog")
                .contains("Save changes")
                .contains("Editable post")
                .contains("Saved <b>body</b>")
                .contains("data-method=\"PUT\"")
                .contains("data-url=\"/api/blogs/" + blogId + "\"")
                .contains("checked=\"checked\"");

        mockMvc.perform(get("/blogs/{id}/edit", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void blogDetailRendersSanitizedBodyTagsCommentsAndDeleteActions() throws Exception {
        int authorId = createUser("Detail Author", uniqueEmail("detail-author"), 1);
        int commenterId = createUser("Commenter Person", uniqueEmail("commenter-person"), 1);
        int blogId = createBlog(authorId, 1, "Detail Post", "<p>Safe <b>html</b></p><script>alert(1)</script>", List.of(1));
        createComment(blogId, authorId, "Older comment");
        createComment(blogId, commenterId, "Newer comment");

        String page = html(mockMvc.perform(get("/blogs/{id}", blogId)).andExpect(status().isOk()).andReturn());
        assertThat(page)
                .contains("Detail Post")
                .contains("Detail Author")
                .contains("Technology")
                .contains("tag_id=1")
                .contains("Safe <b>html</b>")
                .doesNotContain("<script>alert(1)</script>")
                .contains("Comments (2)")
                .contains("Older comment")
                .contains("Newer comment")
                .contains("Commenter Person")
                .contains("Post comment")
                .contains("Comment as")
                .contains("id=\"deleteDialog\"")
                .contains("data-delete-type=\"comment\"")
                .contains("data-delete-url=\"/api/blogs/" + blogId + "\"");
        assertThat(page.indexOf("Newer comment")).isLessThan(page.indexOf("Older comment"));

        String flashed = html(mockMvc.perform(get("/blogs/{id}", blogId).param("flash", "Comment posted"))
                .andExpect(status().isOk()).andReturn());
        assertThat(flashed).contains("Comment posted");

        mockMvc.perform(get("/blogs/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void trashPageShowsDeletedItemsWithRestoreAndDeleteForever() throws Exception {
        String email = uniqueEmail("trashui");
        int userId = createUser("Trashed Person", email, 1);
        int blogId = createBlog(userId, 1, "Trashed Post", "<p>Body</p>", List.of(1));
        mockMvc.perform(delete("/api/blogs/{id}", blogId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/users/{id}", userId)).andExpect(status().isNoContent());

        String page = html(mockMvc.perform(get("/trash").param("flash", "Blog restored"))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(page)
                .contains("Trashed Person")
                .contains("Trashed Post")
                .contains("Restore")
                .contains("Delete forever")
                .contains("data-delete-mode=\"permanent\"")
                .contains("data-restore-url=\"/api/trash/users/" + userId + "/restore\"")
                .contains("data-restore-url=\"/api/trash/blogs/" + blogId + "/restore\"")
                .contains("data-restore-target=\"/users\"")
                .contains("data-restore-target=\"/blogs\"")
                .contains("data-delete-url=\"/api/trash/users/" + userId + "\"")
                .contains("data-delete-url=\"/api/trash/blogs/" + blogId + "\"")
                .contains("id=\"deleteDialog\"")
                .contains("Blog restored")
                .contains("href=\"/trash\"");
    }
}
