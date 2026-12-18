package com.myblog.web.api;

import com.myblog.dto.BlogDetailDto;
import com.myblog.dto.TrashBlogDto;
import com.myblog.dto.TrashUserDto;
import com.myblog.dto.UserDto;
import com.myblog.service.TrashService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trash")
public class TrashApiController {

    private final TrashService trashService;

    public TrashApiController(TrashService trashService) {
        this.trashService = trashService;
    }

    @GetMapping("/users")
    public List<TrashUserDto> users() {
        return trashService.listDeletedUsers();
    }

    @GetMapping("/blogs")
    public List<TrashBlogDto> blogs() {
        return trashService.listDeletedBlogs();
    }

    @PostMapping("/users/{id}/restore")
    public UserDto restoreUser(@PathVariable("id") Integer id) {
        return trashService.restoreUser(id);
    }

    @PostMapping("/blogs/{id}/restore")
    public BlogDetailDto restoreBlog(@PathVariable("id") Integer id) {
        return trashService.restoreBlog(id);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id) {
        trashService.deleteUserPermanently(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/blogs/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable("id") Integer id) {
        trashService.deleteBlogPermanently(id);
        return ResponseEntity.noContent().build();
    }
}
