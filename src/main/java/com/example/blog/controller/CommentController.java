package com.example.blog.controller;

import com.example.blog.common.dto.ApiResponse;
import com.example.blog.common.dto.CommentRequest;
import com.example.blog.common.dto.CommentResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/articles/{articleId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping
    public ApiResponse<PageResult<CommentResponse>> list(
            @PathVariable Long articleId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResult<CommentResponse> result = commentService.getArticleComments(articleId, page, size);
        return ApiResponse.success(result);
    }

    @PostMapping
    public ApiResponse<CommentResponse> create(
            @PathVariable Long articleId,
            @Valid @RequestBody CommentRequest request) {
        commentService.createComment(articleId, request);
        return ApiResponse.success("评论已提交，待审核通过后展示", null);
    }
}
