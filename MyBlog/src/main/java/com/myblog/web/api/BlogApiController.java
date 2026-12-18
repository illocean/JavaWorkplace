package com.myblog.web.api;

import com.myblog.dto.BlogDetailDto;
import com.myblog.dto.BlogListItemDto;
import com.myblog.dto.BlogRequest;
import com.myblog.dto.CommentDto;
import com.myblog.dto.CommentRequest;
import com.myblog.dto.PageResponse;
import com.myblog.service.BlogService;
import com.myblog.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
public class BlogApiController {

    private final BlogService blogService;
    private final CommentService commentService;

    public BlogApiController(BlogService blogService, CommentService commentService) {
        this.blogService = blogService;
        this.commentService = commentService;
    }

    @GetMapping
    public PageResponse<BlogListItemDto> list(@RequestParam(name = "q", required = false) String q,
                                              @RequestParam(name = "author_id", required = false) Integer authorId,
                                              @RequestParam(name = "category_id", required = false) Integer categoryId,
                                              @RequestParam(name = "tag_id", required = false) Integer tagId,
                                              @RequestParam(name = "page", required = false) Integer page) {
        return blogService.searchBlogs(q, authorId, categoryId, tagId, page == null ? 1 : page);
    }

    @GetMapping("/{id}")
    public BlogDetailDto get(@PathVariable("id") Integer id) {
        return blogService.getBlog(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlogDetailDto create(@Valid @RequestBody BlogRequest request) {
        return blogService.createBlog(request);
    }

    @PutMapping("/{id}")
    public BlogDetailDto update(@PathVariable("id") Integer id, @Valid @RequestBody BlogRequest request) {
        return blogService.updateBlog(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        blogService.softDeleteBlog(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    public List<CommentDto> listComments(@PathVariable("id") Integer id) {
        return commentService.listComments(id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto addComment(@PathVariable("id") Integer id, @Valid @RequestBody CommentRequest request) {
        return commentService.addComment(id, request);
    }
}
