package com.myblog.web.ui;

import com.myblog.dto.PageResponse;
import com.myblog.dto.UserDto;
import com.myblog.service.LookupService;
import com.myblog.service.UserService;
import com.myblog.web.ui.view.UserRowVm;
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
public class UsersUiController {

    private final UserService userService;
    private final LookupService lookupService;

    public UsersUiController(UserService userService, LookupService lookupService) {
        this.userService = userService;
        this.lookupService = lookupService;
    }

    @GetMapping("/users")
    public String users(@RequestParam(name = "q", required = false) String q,
                        @RequestParam(name = "status_id", required = false) Integer statusId,
                        @RequestParam(name = "page", required = false) Integer page,
                        @RequestParam(name = "flash", required = false) String flash,
                        Model model) {
        int pageNumber = page == null ? 1 : Math.max(page, 1);
        PageResponse<UserDto> result = userService.searchUsers(q, statusId, pageNumber);
        List<UserRowVm> rows = result.items().stream()
                .map(u -> new UserRowVm(u.id(), u.name(), u.email(), u.statusName(),
                        UiFormat.blogCountLabel(u.blogCount())))
                .toList();

        model.addAttribute("rows", rows);
        model.addAttribute("statuses", lookupService.statuses());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("statusId", statusId);
        model.addAttribute("flash", flash);
        model.addAttribute("pager", Pagers.build(result.page(), result.totalPages(), p -> usersUrl(q, statusId, p)));
        return "users";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        populateForm(model, false, null, "", "", null);
        return "user-form";
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable("id") Integer id, Model model) {
        UserDto user = userService.findUserOrNull(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        populateForm(model, true, user.id(), user.name(), user.email(), user.statusId());
        return "user-form";
    }

    private void populateForm(Model model, boolean editing, Integer userId, String name, String email, Integer statusId) {
        model.addAttribute("mode", editing ? "edit" : "create");
        model.addAttribute("userId", userId);
        model.addAttribute("pageTitle", editing ? "Edit user" : "Add user");
        model.addAttribute("subtitle", editing
                ? "Update this user's details and save your changes."
                : "Add a new user to MyBlog.");
        model.addAttribute("submitLabel", editing ? "Save changes" : "Save user");
        model.addAttribute("name", name == null ? "" : name);
        model.addAttribute("email", email == null ? "" : email);
        model.addAttribute("statusId", statusId);
        model.addAttribute("statuses", lookupService.statuses());
        model.addAttribute("apiUrl", editing ? "/api/users/" + userId : "/api/users");
        model.addAttribute("apiMethod", editing ? "PUT" : "POST");
        model.addAttribute("successMessage", editing ? "User updated" : "User saved");
        model.addAttribute("cancelUrl", "/users");
    }

    private String usersUrl(String q, Integer statusId, int page) {
        StringBuilder url = new StringBuilder("/users?");
        String query = q == null ? "" : q.trim();
        if (!query.isEmpty()) {
            url.append("q=").append(URLEncoder.encode(query, StandardCharsets.UTF_8)).append("&");
        }
        if (statusId != null) {
            url.append("status_id=").append(statusId).append("&");
        }
        url.append("page=").append(page);
        return url.toString();
    }
}
