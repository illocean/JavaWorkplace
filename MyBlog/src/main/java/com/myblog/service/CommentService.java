package com.myblog.service;

import com.myblog.dto.CommentDto;
import com.myblog.dto.CommentRequest;
import com.myblog.exception.ApiException;
import com.myblog.mapper.BlogMapper;
import com.myblog.mapper.CommentMapper;
import com.myblog.mapper.UserMapper;
import com.myblog.model.CommentRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {

    private final CommentMapper commentMapper;
    private final BlogMapper blogMapper;
    private final UserMapper userMapper;

    public CommentService(CommentMapper commentMapper, BlogMapper blogMapper, UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.blogMapper = blogMapper;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public List<CommentDto> listComments(Integer blogId) {
        if (blogMapper.countActiveById(blogId) == 0) {
            throw ApiException.notFound("Blog not found");
        }
        return commentMapper.findByBlogId(blogId).stream().map(CommentDto::from).toList();
    }

    @Transactional
    public CommentDto addComment(Integer blogId, CommentRequest request) {
        if (blogMapper.countActiveById(blogId) == 0) {
            throw ApiException.notFound("Blog not found");
        }
        if (request.userId() == null || userMapper.countActiveById(request.userId()) == 0) {
            Map<String, String> errors = new LinkedHashMap<>();
            errors.put("user_id", "Commenter not found");
            throw ApiException.badRequest("Validation failed", errors);
        }
        CommentRow row = new CommentRow();
        row.setBlogId(blogId);
        row.setUserId(request.userId());
        row.setBody(request.body().trim());
        row.setCreatedAt(UserService.now());
        commentMapper.insert(row);
        return CommentDto.from(commentMapper.findById(row.getId()));
    }

    @Transactional
    public void deleteComment(Integer id) {
        if (commentMapper.deleteById(id) == 0) {
            throw ApiException.notFound("Comment not found");
        }
    }
}
