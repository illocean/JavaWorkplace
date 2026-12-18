package com.myblog.mapper;

import com.myblog.model.BlogRow;
import com.myblog.model.IdName;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BlogMapper {

    List<BlogRow> search(@Param("q") String q, @Param("authorId") Integer authorId,
                         @Param("categoryId") Integer categoryId, @Param("tagId") Integer tagId,
                         @Param("limit") int limit, @Param("offset") int offset);

    long countSearch(@Param("q") String q, @Param("authorId") Integer authorId,
                     @Param("categoryId") Integer categoryId, @Param("tagId") Integer tagId);

    BlogRow findActiveById(@Param("id") Integer id);

    int countActiveById(@Param("id") Integer id);

    int insert(BlogRow row);

    int update(BlogRow row);

    int softDelete(@Param("id") Integer id, @Param("deletedAt") LocalDateTime deletedAt);

    List<IdName> findTagsByBlogId(@Param("blogId") Integer blogId);

    int deleteBlogTags(@Param("blogId") Integer blogId);

    int insertBlogTags(@Param("blogId") Integer blogId, @Param("tagIds") List<Integer> tagIds);

    int countExistingTags(@Param("tagIds") List<Integer> tagIds);
}
