package com.example.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.dto.ArticleListResponse;
import com.example.blog.common.dto.ArticleRequest;
import com.example.blog.common.dto.ArticleResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.entity.Article;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Category;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;
import com.example.blog.mapper.*;
import com.example.blog.service.impl.ArticleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    private ArticleMapper articleMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private TagMapper tagMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ArticleServiceImpl articleService;

    private Article sampleArticle;
    private Category sampleCategory;
    private Tag sampleTag;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Tech");

        sampleTag = new Tag();
        sampleTag.setId(1L);
        sampleTag.setName("Java");

        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("admin");
        sampleUser.setNickname("Administrator");

        sampleArticle = new Article();
        sampleArticle.setId(1L);
        sampleArticle.setTitle("Test Article");
        sampleArticle.setContent("Content");
        sampleArticle.setSummary("Summary");
        sampleArticle.setCategoryId(1L);
        sampleArticle.setAuthorId(1L);
        sampleArticle.setStatus("PUBLISHED");
    }

    @Test
    void getArticleById_Success() {
        when(articleMapper.selectById(1L)).thenReturn(sampleArticle);
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(userMapper.selectById(1L)).thenReturn(sampleUser);
        when(articleTagMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                Collections.singletonList(new ArticleTag(1L, 1L))
        );
        when(tagMapper.selectBatchIds(Collections.singletonList(1L)))
                .thenReturn(Collections.singletonList(sampleTag));

        ArticleResponse response = articleService.getArticleById(1L);

        assertNotNull(response);
        assertEquals("Test Article", response.getTitle());
        assertEquals("Tech", response.getCategoryName());
        assertEquals("Administrator", response.getAuthorName());
        assertEquals(1, response.getTags().size());
        assertEquals("Java", response.getTags().get(0).getName());
    }

    @Test
    void getArticleById_NotFound() {
        when(articleMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> articleService.getArticleById(999L));
    }

    @Test
    void createArticle_Success() {
        ArticleRequest request = new ArticleRequest();
        request.setTitle("New Article");
        request.setContent("New Content");
        request.setSummary("New Summary");
        request.setCategoryId(1L);
        request.setStatus("PUBLISHED");
        request.setTagIds(Collections.singletonList(1L));

        when(articleMapper.insert(any(Article.class))).thenAnswer(invocation -> {
            Article a = invocation.getArgument(0);
            a.setId(2L); // simulate auto-generated ID
            return 1;
        });
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(userMapper.selectById(1L)).thenReturn(sampleUser);
        when(articleTagMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(new ArticleTag(2L, 1L)));
        when(tagMapper.selectBatchIds(Collections.singletonList(1L)))
                .thenReturn(Collections.singletonList(sampleTag));
        when(tagMapper.selectById(1L)).thenReturn(sampleTag);

        ArticleResponse response = articleService.createArticle(request, 1L);

        assertNotNull(response);
        assertEquals("New Article", response.getTitle());
        verify(articleMapper).insert(any(Article.class));
        verify(articleTagMapper).insert(any(ArticleTag.class));
    }

    @Test
    void deleteArticle_Success() {
        when(articleMapper.selectById(1L)).thenReturn(sampleArticle);

        articleService.deleteArticle(1L);

        verify(articleTagMapper).delete(any(LambdaQueryWrapper.class));
        verify(articleMapper).deleteById(1L);
    }

    @Test
    void deleteArticle_NotFound() {
        when(articleMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> articleService.deleteArticle(999L));
    }

    @SuppressWarnings("unchecked")
    @Test
    void listArticles_WithPagination() {
        Page<Article> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(sampleArticle));
        page.setTotal(1);

        when(articleMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(userMapper.selectById(1L)).thenReturn(sampleUser);
        when(articleTagMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(new ArticleTag(1L, 1L)));
        when(tagMapper.selectBatchIds(Collections.singletonList(1L)))
                .thenReturn(Collections.singletonList(sampleTag));

        PageResult<ArticleListResponse> result = articleService.listArticles(1, 10, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("Test Article", result.getRecords().get(0).getTitle());
    }
}
