package com.myblog.mapper;

import com.myblog.model.CommentRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommentMapper {

    List<CommentRow> findByBlogId(@Param("blogId") Integer blogId);

    CommentRow findById(@Param("id") Integer id);

    int insert(CommentRow row);

    int deleteById(@Param("id") Integer id);
}
