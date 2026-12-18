package com.myblog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    protected String uniqueEmail(String prefix) {
        return prefix + "-" + System.nanoTime() + "@example.com";
    }

    protected ObjectNode userBody(String name, String email, Integer statusId) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("name", name);
        node.put("email", email);
        if (statusId == null) {
            node.putNull("status_id");
        } else {
            node.put("status_id", statusId);
        }
        return node;
    }

    protected int createUser(String name, String email, Integer statusId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBody(name, email, statusId).toString()))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(result).get("id").asInt();
    }

    protected ObjectNode blogBody(Integer userId, Integer categoryId, String title, String description,
                                  String body, List<Integer> tagIds) {
        ObjectNode node = objectMapper.createObjectNode();
        if (userId == null) {
            node.putNull("user_id");
        } else {
            node.put("user_id", userId);
        }
        if (categoryId == null) {
            node.putNull("category_id");
        } else {
            node.put("category_id", categoryId);
        }
        if (title == null) {
            node.putNull("title");
        } else {
            node.put("title", title);
        }
        if (description == null) {
            node.putNull("description");
        } else {
            node.put("description", description);
        }
        if (body == null) {
            node.putNull("body");
        } else {
            node.put("body", body);
        }
        ArrayNode tags = node.putArray("tag_ids");
        if (tagIds != null) {
            tagIds.forEach(tags::add);
        }
        return node;
    }

    protected int createBlog(int userId, Integer categoryId, String title, String body, List<Integer> tagIds) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blogBody(userId, categoryId, title, "Description of " + title, body, tagIds).toString()))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(result).get("id").asInt();
    }

    protected int createComment(int blogId, int userId, String body) throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("user_id", userId);
        node.put("body", body);
        MvcResult result = mockMvc.perform(post("/api/blogs/{id}/comments", blogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(result).get("id").asInt();
    }
}
