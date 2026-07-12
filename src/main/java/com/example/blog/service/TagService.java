package com.example.blog.service;

import com.example.blog.common.dto.TagRequest;
import com.example.blog.common.dto.TagResponse;

import java.util.List;

public interface TagService {

    List<TagResponse> listAll();

    TagResponse getById(Long id);

    TagResponse create(TagRequest request);

    void delete(Long id);
}
