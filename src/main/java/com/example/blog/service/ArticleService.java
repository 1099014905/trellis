package com.example.blog.service;

import com.example.blog.common.dto.ArticleListResponse;
import com.example.blog.common.dto.ArticleRequest;
import com.example.blog.common.dto.ArticleResponse;
import com.example.blog.common.dto.PageResult;

public interface ArticleService {

    PageResult<ArticleListResponse> listArticles(int page, int size, Long categoryId, Long tagId, String status, String keyword);

    ArticleResponse getArticleById(Long id);

    ArticleResponse createArticle(ArticleRequest request, Long authorId);

    ArticleResponse updateArticle(Long id, ArticleRequest request);

    void deleteArticle(Long id);
}
