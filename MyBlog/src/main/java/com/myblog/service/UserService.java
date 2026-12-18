package com.myblog.service;

import com.myblog.dto.PageResponse;
import com.myblog.dto.UserDto;
import com.myblog.dto.UserOptionDto;
import com.myblog.dto.UserRequest;
import com.myblog.exception.ApiException;
import com.myblog.mapper.LookupMapper;
import com.myblog.mapper.UserMapper;
import com.myblog.model.UserRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    public static final int PAGE_SIZE = 10;

    private final UserMapper userMapper;
    private final LookupMapper lookupMapper;

    public UserService(UserMapper userMapper, LookupMapper lookupMapper) {
        this.userMapper = userMapper;
        this.lookupMapper = lookupMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> searchUsers(String q, Integer statusId, int page) {
        int pageNumber = Math.max(page, 1);
        String query = normalize(q);
        long totalItems = userMapper.countSearch(query, statusId);
        int offset = (pageNumber - 1) * PAGE_SIZE;
        List<UserDto> items = totalItems == 0
                ? List.of()
                : userMapper.search(query, statusId, PAGE_SIZE, offset).stream().map(UserDto::from).toList();
        return PageResponse.of(items, pageNumber, totalItems, PAGE_SIZE);
    }

    @Transactional(readOnly = true)
    public UserDto getUser(Integer id) {
        UserRow row = userMapper.findActiveById(id);
        if (row == null) {
            throw ApiException.notFound("User not found");
        }
        return UserDto.from(row);
    }

    /** Returns null instead of throwing when the user is missing (used by the UI). */
    @Transactional(readOnly = true)
    public UserDto findUserOrNull(Integer id) {
        UserRow row = userMapper.findActiveById(id);
        return row == null ? null : UserDto.from(row);
    }

    @Transactional
    public UserDto createUser(UserRequest request) {
        String name = request.name().trim();
        String email = request.email().trim();
        validateStatus(request.statusId());
        ensureEmailAvailable(email, null);

        UserRow row = new UserRow();
        row.setName(name);
        row.setEmail(email);
        row.setStatusId(request.statusId());
        row.setCreatedAt(now());
        userMapper.insert(row);
        return getUser(row.getId());
    }

    @Transactional
    public UserDto updateUser(Integer id, UserRequest request) {
        UserRow existing = userMapper.findActiveById(id);
        if (existing == null) {
            throw ApiException.notFound("User not found");
        }
        String name = request.name().trim();
        String email = request.email().trim();
        validateStatus(request.statusId());
        ensureEmailAvailable(email, id);

        UserRow row = new UserRow();
        row.setId(id);
        row.setName(name);
        row.setEmail(email);
        row.setStatusId(request.statusId());
        if (userMapper.update(row) == 0) {
            throw ApiException.notFound("User not found");
        }
        return getUser(id);
    }

    @Transactional
    public void softDeleteUser(Integer id) {
        if (userMapper.softDelete(id, now()) == 0) {
            throw ApiException.notFound("User not found");
        }
    }

    @Transactional(readOnly = true)
    public List<UserOptionDto> activeUserOptions() {
        return userMapper.findOptions().stream()
                .map(row -> new UserOptionDto(row.getId(), row.getName()))
                .toList();
    }

    private void validateStatus(Integer statusId) {
        if (statusId != null && lookupMapper.countStatusById(statusId) == 0) {
            Map<String, String> errors = new LinkedHashMap<>();
            errors.put("status_id", "Status not found");
            throw ApiException.badRequest("Validation failed", errors);
        }
    }

    private void ensureEmailAvailable(String email, Integer excludeId) {
        if (userMapper.countByEmail(email, excludeId) > 0) {
            Map<String, String> errors = new LinkedHashMap<>();
            errors.put("email", "Email is already in use");
            throw ApiException.conflict("Email already exists", errors);
        }
    }

    static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
