package com.myblog.web.ui;

import com.myblog.dto.BlogDetailDto;
import com.myblog.dto.BlogListItemDto;
import com.myblog.dto.PageResponse;
import com.myblog.dto.TagDto;
import com.myblog.service.BlogService;
import com.myblog.service.CommentService;
import com.myblog.service.HtmlSanitizer;
import com.myblog.service.LookupService;
import com.myblog.service.UserService;
import com.myblog.web.ui.view.BlogCardVm;
import com.myblog.web.ui.view.CommentVm;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class BlogsUiController {

    private static final int DESCRIPTION_LENGTH = 90;

    private final BlogService blogService;
    private final CommentService commentService;
    private final UserService userService;
    private final LookupService lookupService;
    private final HtmlSanitizer htmlSanitizer;

    public BlogsUiController(BlogService blogService, CommentService commentService,
                             UserService userService, LookupService lookupService,
                             HtmlSanitizer htmlSanitizer) {
        this.blogService = blogService;
        this.commentService = commentService;
        this.userService = userService;
        this.lookupService = lookupService;
        this.htmlSanitizer = htmlSanitizer;
    }

    @GetMapping("/blogs")
    public String blogs(@RequestParam(name = "q", required = false) String q,
                        @RequestParam(name = "author_id", required = false) Integer authorId,
                        @RequestParam(name = "category_id", required = false) Integer categoryId,
                        @RequestParam(name = "tag_id", required = false) Integer tagId,
                        @RequestParam(name = "page", required = false) Integer page,
                        @RequestParam(name = "flash", required = false) String flash,
                        Model model) {
        int pageNumber = page == null ? 1 : Math.max(page, 1);
        PageResponse<BlogListItemDto> result = blogService.searchBlogs(q, authorId, categoryId, tagId, pageNumber);
        List<BlogCardVm> cards = result.items().stream()
                .map(b -> new BlogCardVm(
                        b.id(),
                        b.title(),
                        UiFormat.shortText(b.description(), DESCRIPTION_LENGTH),
                        b.authorName(),
                        b.categoryName(),
                        UiFormat.date(b.createdAt())))
                .toList();
        TagDto tag = lookupService.findTagOrNull(tagId);

        model.addAttribute("cards", cards);
        model.addAttribute("authors", userService.activeUserOptions());
        model.addAttribute("categories", lookupService.categories());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("authorId", authorId);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("tagId", tagId);
        model.addAttribute("tagName", tag == null ? null : tag.name());
        model.addAttribute("flash", flash);
        model.addAttribute("pager", Pagers.build(result.page(), result.totalPages(),
                p -> blogsUrl(q, authorId, categoryId, tagId, p)));
        return "blogs";
    }

    @GetMapping("/blogs/new")
    public String newBlog(Model model) {
        populateForm(model, null);
        return "blog-form";
    }

    @GetMapping("/blogs/{id}/edit")
    public String editBlog(@PathVariable("id") Integer id, Model model) {
        BlogDetailDto blog = blogService.findBlogOrNull(id);
        if (blog == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found");
        }
        populateForm(model, blog);
        return "blog-form";
    }

    @GetMapping("/blogs/{id}")
    public String blogDetail(@PathVariable("id") Integer id,
                             @RequestParam(name = "flash", required = false) String flash,
                             Model model) {
        BlogDetailDto blog = blogService.findBlogOrNull(id);
        if (blog == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog not found");
        }
        List<CommentVm> comments = commentService.listComments(id).stream()
                .map(c -> new CommentVm(c.id(), c.userName(), UiFormat.timeAgo(c.createdAt()), c.body()))
                .toList();

        model.addAttribute("blog", blog);
        model.addAttribute("dateLabel", UiFormat.date(blog.createdAt()));
        model.addAttribute("bodyHtml", htmlSanitizer.clean(blog.body()));
        model.addAttribute("comments", comments);
        model.addAttribute("users", userService.activeUserOptions());
        model.addAttribute("flash", flash);
        return "blog-detail";
    }

    private void populateForm(Model model, BlogDetailDto blog) {
        boolean editing = blog != null;
        model.addAttribute("mode", editing ? "edit" : "create");
        model.addAttribute("blogId", editing ? blog.id() : null);
        model.addAttribute("pageTitle", editing ? "Edit blog" : "Create blog");
        model.addAttribute("subtitle", editing
                ? "Change this blog post and save your changes."
                : "Write a new blog post for MyBlog.");
        model.addAttribute("submitLabel", editing ? "Save changes" : "Publish blog");
        model.addAttribute("cancelUrl", editing ? "/blogs/" + blog.id() : "/blogs");
        model.addAttribute("authors", userService.activeUserOptions());
        model.addAttribute("categories", lookupService.categories());
        model.addAttribute("tags", lookupService.tags());
        model.addAttribute("authorId", editing ? blog.authorId() : null);
        model.addAttribute("categoryId", editing ? blog.categoryId() : null);
        model.addAttribute("title", editing ? blog.title() : "");
        model.addAttribute("description", editing && blog.description() != null ? blog.description() : "");
        model.addAttribute("body", editing ? htmlSanitizer.clean(blog.body()) : "");
        model.addAttribute("selectedTagIds", editing
                ? blog.tags().stream().map(TagDto::id).toList()
                : List.<Integer>of());
        model.addAttribute("apiUrl", editing ? "/api/blogs/" + blog.id() : "/api/blogs");
        model.addAttribute("apiMethod", editing ? "PUT" : "POST");
        model.addAttribute("successMessage", editing ? "Blog updated" : "Blog published");
    }

    private String blogsUrl(String q, Integer authorId, Integer categoryId, Integer tagId, int page) {
        StringBuilder url = new StringBuilder("/blogs?");
        String query = q == null ? "" : q.trim();
        if (!query.isEmpty()) {
            url.append("q=").append(URLEncoder.encode(query, StandardCharsets.UTF_8)).append("&");
        }
        if (authorId != null) {
            url.append("author_id=").append(authorId).append("&");
        }
        if (categoryId != null) {
            url.append("category_id=").append(categoryId).append("&");
        }
        if (tagId != null) {
            url.append("tag_id=").append(tagId).append("&");
        }
        url.append("page=").append(page);
        return url.toString();
    }
}
