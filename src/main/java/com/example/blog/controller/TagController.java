package com.example.blog.controller;

import com.example.blog.common.dto.ApiResponse;
import com.example.blog.common.dto.TagRequest;
import com.example.blog.common.dto.TagResponse;
import com.example.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping
    public ApiResponse<List<TagResponse>> listAll() {
        return ApiResponse.success(tagService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<TagResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(tagService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TagResponse> create(@Valid @RequestBody TagRequest request) {
        return ApiResponse.success("标签创建成功", tagService.create(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return ApiResponse.success("标签删除成功", null);
    }
}
