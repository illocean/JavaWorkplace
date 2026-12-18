package com.myblog.service;

import com.myblog.dto.BlogDetailDto;
import com.myblog.dto.BlogListItemDto;
import com.myblog.dto.BlogRequest;
import com.myblog.dto.PageResponse;
import com.myblog.dto.TagDto;
import com.myblog.exception.ApiException;
import com.myblog.mapper.BlogMapper;
import com.myblog.mapper.LookupMapper;
import com.myblog.mapper.UserMapper;
import com.myblog.model.BlogRow;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class BlogService {

    public static final int PAGE_SIZE = 9;

    private final BlogMapper blogMapper;
    private final UserMapper userMapper;
    private final LookupMapper lookupMapper;
    private final HtmlSanitizer htmlSanitizer;

    public BlogService(BlogMapper blogMapper, UserMapper userMapper, LookupMapper lookupMapper,
                       HtmlSanitizer htmlSanitizer) {
        this.blogMapper = blogMapper;
        this.userMapper = userMapper;
        this.lookupMapper = lookupMapper;
        this.htmlSanitizer = htmlSanitizer;
    }

    @Transactional(readOnly = true)
    public PageResponse<BlogListItemDto> searchBlogs(String q, Integer authorId, Integer categoryId,
                                                     Integer tagId, int page) {
        int pageNumber = Math.max(page, 1);
        String query = UserService.normalize(q);
        long totalItems = blogMapper.countSearch(query, authorId, categoryId, tagId);
        int offset = (pageNumber - 1) * PAGE_SIZE;
        List<BlogListItemDto> items = totalItems == 0
                ? List.of()
                : blogMapper.search(query, authorId, categoryId, tagId, PAGE_SIZE, offset).stream()
                        .map(BlogListItemDto::from).toList();
        return PageResponse.of(items, pageNumber, totalItems, PAGE_SIZE);
    }

    @Transactional(readOnly = true)
    public BlogDetailDto getBlog(Integer id) {
        BlogRow row = blogMapper.findActiveById(id);
        if (row == null) {
            throw ApiException.notFound("Blog not found");
        }
        return toDetail(row);
    }

    /** Returns null instead of throwing when the blog is missing (used by the UI). */
    @Transactional(readOnly = true)
    public BlogDetailDto findBlogOrNull(Integer id) {
        BlogRow row = blogMapper.findActiveById(id);
        return row == null ? null : toDetail(row);
    }

    @Transactional
    public BlogDetailDto createBlog(BlogRequest request) {
        validateRequest(request);
        BlogRow row = new BlogRow();
        applyRequest(row, request);
        row.setCreatedAt(UserService.now());
        blogMapper.insert(row);
        saveTags(row.getId(), request.tagIds());
        return getBlog(row.getId());
    }

    @Transactional
    public BlogDetailDto updateBlog(Integer id, BlogRequest request) {
        BlogRow existing = blogMapper.findActiveById(id);
        if (existing == null) {
            throw ApiException.notFound("Blog not found");
        }
        validateRequest(request);
        BlogRow row = new BlogRow();
        row.setId(id);
        applyRequest(row, request);
        if (blogMapper.update(row) == 0) {
            throw ApiException.notFound("Blog not found");
        }
        blogMapper.deleteBlogTags(id);
        saveTags(id, request.tagIds());
        return getBlog(id);
    }

    @Transactional
    public void softDeleteBlog(Integer id) {
        if (blogMapper.softDelete(id, UserService.now()) == 0) {
            throw ApiException.notFound("Blog not found");
        }
    }

    private void applyRequest(BlogRow row, BlogRequest request) {
        row.setUserId(request.userId());
        row.setCategoryId(request.categoryId());
        row.setTitle(request.title().trim());
        String description = request.description() == null ? null : request.description().trim();
        row.setDescription(description == null || description.isEmpty() ? null : description);
        row.setBody(htmlSanitizer.clean(request.body()));
    }

    private void validateRequest(BlogRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request.userId() == null) {
            errors.put("user_id", "Author is required");
        } else if (userMapper.countActiveById(request.userId()) == 0) {
            errors.put("user_id", "Author not found");
        }
        if (request.categoryId() != null && lookupMapper.countCategoryById(request.categoryId()) == 0) {
            errors.put("category_id", "Category not found");
        }
        List<Integer> tagIds = distinctTagIds(request.tagIds(), errors);
        if (!tagIds.isEmpty() && blogMapper.countExistingTags(tagIds) != tagIds.size()) {
            errors.put("tag_ids", "One or more tags do not exist");
        }
        String cleanedBody = htmlSanitizer.clean(request.body());
        if (request.body() != null && !request.body().isBlank() && Jsoup.parse(cleanedBody).text().trim().isEmpty()) {
            errors.put("body", "Body is required");
        }
        if (!errors.isEmpty()) {
            throw ApiException.badRequest("Validation failed", errors);
        }
    }

    private List<Integer> distinctTagIds(List<Integer> tagIds, Map<String, String> errors) {
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<Integer> distinct = new LinkedHashSet<>();
        for (Integer tagId : tagIds) {
            if (tagId == null) {
                errors.put("tag_ids", "Tag ids must be numbers");
            } else {
                distinct.add(tagId);
            }
        }
        return new ArrayList<>(distinct);
    }

    private void saveTags(Integer blogId, List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        LinkedHashSet<Integer> distinct = new LinkedHashSet<>();
        for (Integer tagId : tagIds) {
            if (tagId != null) {
                distinct.add(tagId);
            }
        }
        if (!distinct.isEmpty()) {
            blogMapper.insertBlogTags(blogId, new ArrayList<>(distinct));
        }
    }

    private BlogDetailDto toDetail(BlogRow row) {
        List<TagDto> tags = blogMapper.findTagsByBlogId(row.getId()).stream()
                .map(tag -> new TagDto(tag.getId(), tag.getName()))
                .toList();
        return new BlogDetailDto(
                row.getId(),
                row.getTitle(),
                row.getDescription(),
                row.getBody(),
                row.getUserId(),
                row.getAuthorName(),
                row.getCategoryId(),
                row.getCategoryName(),
                tags,
                row.getCreatedAt());
    }
}
