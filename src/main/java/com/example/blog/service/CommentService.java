package com.example.blog.service;

import com.example.blog.common.dto.CommentRequest;
import com.example.blog.common.dto.CommentResponse;
import com.example.blog.common.dto.PageResult;

public interface CommentService {

    PageResult<CommentResponse> getArticleComments(Long articleId, int page, int size);

    CommentResponse createComment(Long articleId, CommentRequest request);

    PageResult<CommentResponse> getAdminComments(int page, int size, Long articleId, String status);

    CommentResponse approveComment(Long id);

    void deleteComment(Long id);

    long countByArticleId(Long articleId);
}
