package com.myblog.web.api;

import com.myblog.dto.CategoryDto;
import com.myblog.dto.StatusDto;
import com.myblog.dto.TagDto;
import com.myblog.service.LookupService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LookupApiController {

    private final LookupService lookupService;

    public LookupApiController(LookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("/statuses")
    public List<StatusDto> statuses() {
        return lookupService.statuses();
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return lookupService.categories();
    }

    @GetMapping("/tags")
    public List<TagDto> tags() {
        return lookupService.tags();
    }
}
