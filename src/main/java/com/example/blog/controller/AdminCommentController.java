package com.example.blog.controller;

import com.example.blog.common.dto.ApiResponse;
import com.example.blog.common.dto.CommentResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping
    public ApiResponse<PageResult<CommentResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) String status) {
        PageResult<CommentResponse> result = commentService.getAdminComments(page, size, articleId, status);
        return ApiResponse.success(result);
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<CommentResponse> approve(@PathVariable Long id) {
        CommentResponse comment = commentService.approveComment(id);
        return ApiResponse.success("审核通过", comment);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ApiResponse.success("删除成功", null);
    }
}
