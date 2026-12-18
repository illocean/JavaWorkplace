package com.myblog.service;

import com.myblog.dto.BlogDetailDto;
import com.myblog.dto.TrashBlogDto;
import com.myblog.dto.TrashUserDto;
import com.myblog.dto.UserDto;
import com.myblog.exception.ApiException;
import com.myblog.mapper.TrashMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrashService {

    private final TrashMapper trashMapper;
    private final UserService userService;
    private final BlogService blogService;

    public TrashService(TrashMapper trashMapper, UserService userService, BlogService blogService) {
        this.trashMapper = trashMapper;
        this.userService = userService;
        this.blogService = blogService;
    }

    @Transactional(readOnly = true)
    public List<TrashUserDto> listDeletedUsers() {
        return trashMapper.findDeletedUsers().stream().map(TrashUserDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TrashBlogDto> listDeletedBlogs() {
        return trashMapper.findDeletedBlogs().stream().map(TrashBlogDto::from).toList();
    }

    @Transactional
    public UserDto restoreUser(Integer id) {
        if (trashMapper.restoreUser(id) == 0) {
            throw ApiException.notFound("User not found in Trash");
        }
        return userService.getUser(id);
    }

    @Transactional
    public BlogDetailDto restoreBlog(Integer id) {
        if (trashMapper.restoreBlog(id) == 0) {
            throw ApiException.notFound("Blog not found in Trash");
        }
        return blogService.getBlog(id);
    }

    @Transactional
    public void deleteUserPermanently(Integer id) {
        if (trashMapper.findDeletedUserById(id) == null) {
            throw ApiException.notFound("User not found in Trash");
        }
        trashMapper.deleteCommentsByUser(id);
        trashMapper.deleteCommentsOnUserBlogs(id);
        trashMapper.deleteBlogTagsByUserBlogs(id);
        trashMapper.deleteBlogsByUser(id);
        trashMapper.deleteUserPermanently(id);
    }

    @Transactional
    public void deleteBlogPermanently(Integer id) {
        if (trashMapper.findDeletedBlogById(id) == null) {
            throw ApiException.notFound("Blog not found in Trash");
        }
        trashMapper.deleteCommentsByBlog(id);
        trashMapper.deleteBlogTagsByBlog(id);
        trashMapper.deleteBlogPermanently(id);
    }
}
