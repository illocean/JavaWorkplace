package com.myblog.web.api;

import com.myblog.dto.PageResponse;
import com.myblog.dto.UserDto;
import com.myblog.dto.UserOptionDto;
import com.myblog.dto.UserRequest;
import com.myblog.service.UserService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;

    public UserApiController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserDto> list(@RequestParam(name = "q", required = false) String q,
                                      @RequestParam(name = "status_id", required = false) Integer statusId,
                                      @RequestParam(name = "page", required = false) Integer page) {
        return userService.searchUsers(q, statusId, page == null ? 1 : page);
    }

    @GetMapping("/options")
    public List<UserOptionDto> options() {
        return userService.activeUserOptions();
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable("id") Integer id) {
        return userService.getUser(id);
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserRequest request) {
        UserDto created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public UserDto update(@PathVariable("id") Integer id, @Valid @RequestBody UserRequest request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
