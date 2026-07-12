package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.dto.*;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.common.exception.ErrorCode;
import com.example.blog.entity.*;
import com.example.blog.mapper.*;
import com.example.blog.service.ArticleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult<ArticleListResponse> listArticles(int page, int size, Long categoryId, Long tagId, String status, String keyword) {
        // If filtering by tag, first get article IDs for that tag
        if (tagId != null) {
            LambdaQueryWrapper<ArticleTag> tagWrapper = new LambdaQueryWrapper<>();
            tagWrapper.eq(ArticleTag::getTagId, tagId);
            List<ArticleTag> articleTags = articleTagMapper.selectList(tagWrapper);
            List<Long> articleIds = articleTags.stream()
                    .map(ArticleTag::getArticleId)
                    .collect(Collectors.toList());

            if (articleIds.isEmpty()) {
                return PageResult.of(new Page<>(page, size));
            }

            // Build query with article ID filter
            LambdaQueryWrapper<Article> wrapper = buildQueryWrapper(categoryId, null, keyword);
            wrapper.in(Article::getId, articleIds);
            wrapper.orderByDesc(Article::getCreatedAt);

            IPage<Article> articlePage = articleMapper.selectPage(new Page<>(page, size), wrapper);
            return PageResult.of(articlePage.convert(this::convertToListResponse));
        }

        LambdaQueryWrapper<Article> wrapper = buildQueryWrapper(categoryId, status, keyword);
        wrapper.orderByDesc(Article::getCreatedAt);

        IPage<Article> articlePage = articleMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(articlePage.convert(this::convertToListResponse));
    }

    private LambdaQueryWrapper<Article> buildQueryWrapper(Long categoryId, String status, String keyword) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }

        if (StringUtils.hasText(status)) {
            wrapper.eq(Article::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Article::getTitle, keyword);
        }

        return wrapper;
    }

    @Override
    public ArticleResponse getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        return convertToDetailResponse(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleResponse createArticle(ArticleRequest request, Long authorId) {
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategoryId(request.getCategoryId());
        article.setAuthorId(authorId);
        article.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "DRAFT");

        articleMapper.insert(article);

        // Save article-tag associations
        saveArticleTags(article.getId(), request.getTagIds());

        return convertToDetailResponse(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleResponse updateArticle(Long id, ArticleRequest request) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategoryId(request.getCategoryId());
        if (StringUtils.hasText(request.getStatus())) {
            article.setStatus(request.getStatus());
        }

        articleMapper.updateById(article);

        // Update article-tag associations: delete old, insert new
        LambdaQueryWrapper<ArticleTag> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ArticleTag::getArticleId, id);
        articleTagMapper.delete(deleteWrapper);

        saveArticleTags(id, request.getTagIds());

        return convertToDetailResponse(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }

        // Delete article-tag associations
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, id);
        articleTagMapper.delete(wrapper);

        articleMapper.deleteById(id);
    }

    private void saveArticleTags(Long articleId, List<Long> tagIds) {
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                // Verify tag exists
                if (tagMapper.selectById(tagId) != null) {
                    articleTagMapper.insert(new ArticleTag(articleId, tagId));
                }
            }
        }
    }

    private ArticleListResponse convertToListResponse(Article article) {
        String categoryName = getCategoryName(article.getCategoryId());
        String authorName = getAuthorName(article.getAuthorId());
        List<TagResponse> tags = getArticleTags(article.getId());

        ArticleListResponse response = new ArticleListResponse();
        BeanUtils.copyProperties(article, response);
        response.setCategoryName(categoryName);
        response.setAuthorName(authorName);
        response.setTags(tags);
        return response;
    }

    private ArticleResponse convertToDetailResponse(Article article) {
        String categoryName = getCategoryName(article.getCategoryId());
        String authorName = getAuthorName(article.getAuthorId());
        List<TagResponse> tags = getArticleTags(article.getId());

        ArticleResponse response = new ArticleResponse();
        BeanUtils.copyProperties(article, response);
        response.setCategoryName(categoryName);
        response.setAuthorName(authorName);
        response.setTags(tags);
        return response;
    }

    private String getCategoryName(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        Category category = categoryMapper.selectById(categoryId);
        return category != null ? category.getName() : null;
    }

    private String getAuthorName(Long authorId) {
        if (authorId == null) {
            return null;
        }
        User user = userMapper.selectById(authorId);
        return user != null ? user.getNickname() : null;
    }

    private List<TagResponse> getArticleTags(Long articleId) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, articleId);
        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);

        if (articleTags.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> tagIds = articleTags.stream()
                .map(ArticleTag::getTagId)
                .collect(Collectors.toList());

        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        return tags.stream().map(tag -> {
            TagResponse response = new TagResponse();
            BeanUtils.copyProperties(tag, response);
            return response;
        }).collect(Collectors.toList());
    }
}
