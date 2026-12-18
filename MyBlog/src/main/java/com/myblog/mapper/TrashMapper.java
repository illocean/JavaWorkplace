package com.myblog.mapper;

import com.myblog.model.BlogRow;
import com.myblog.model.UserRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TrashMapper {

    List<UserRow> findDeletedUsers();

    List<BlogRow> findDeletedBlogs();

    UserRow findDeletedUserById(@Param("id") Integer id);

    BlogRow findDeletedBlogById(@Param("id") Integer id);

    int restoreUser(@Param("id") Integer id);

    int restoreBlog(@Param("id") Integer id);

    int deleteCommentsByUser(@Param("userId") Integer userId);

    int deleteCommentsOnUserBlogs(@Param("userId") Integer userId);

    int deleteBlogTagsByUserBlogs(@Param("userId") Integer userId);

    int deleteBlogsByUser(@Param("userId") Integer userId);

    int deleteUserPermanently(@Param("id") Integer id);

    int deleteCommentsByBlog(@Param("blogId") Integer blogId);

    int deleteBlogTagsByBlog(@Param("blogId") Integer blogId);

    int deleteBlogPermanently(@Param("id") Integer id);
}
