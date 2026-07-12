package com.example.blog.controller;

import com.example.blog.common.dto.ApiResponse;
import com.example.blog.common.dto.ArticleListResponse;
import com.example.blog.common.dto.ArticleRequest;
import com.example.blog.common.dto.ArticleResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.common.util.JwtUtil;
import com.example.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ApiResponse<PageResult<ArticleListResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        PageResult<ArticleListResponse> result = articleService.listArticles(page, size, categoryId, tagId, status, keyword);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleResponse> getById(@PathVariable Long id) {
        ArticleResponse article = articleService.getArticleById(id);
        return ApiResponse.success(article);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        // Admin user ID is 1 (created by DataInitializer)
        ArticleResponse article = articleService.createArticle(request, 1L);
        return ApiResponse.success("文章创建成功", article);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ArticleResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody ArticleRequest request) {
        ArticleResponse article = articleService.updateArticle(id, request);
        return ApiResponse.success("文章更新成功", article);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ApiResponse.success("文章删除成功", null);
    }
}
