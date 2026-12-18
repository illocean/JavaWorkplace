package com.myblog.service;

import com.myblog.dto.CategoryDto;
import com.myblog.dto.StatusDto;
import com.myblog.dto.TagDto;
import com.myblog.mapper.LookupMapper;
import com.myblog.model.IdName;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LookupService {

    private final LookupMapper lookupMapper;

    public LookupService(LookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    @Transactional(readOnly = true)
    public List<StatusDto> statuses() {
        return lookupMapper.findAllStatuses().stream().map(this::toStatus).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        return lookupMapper.findAllCategories().stream()
                .map(row -> new CategoryDto(row.getId(), row.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TagDto> tags() {
        return lookupMapper.findAllTags().stream()
                .map(row -> new TagDto(row.getId(), row.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TagDto findTagOrNull(Integer id) {
        if (id == null) {
            return null;
        }
        IdName row = lookupMapper.findTagById(id);
        return row == null ? null : new TagDto(row.getId(), row.getName());
    }

    private StatusDto toStatus(IdName row) {
        return new StatusDto(row.getId(), row.getName());
    }
}
