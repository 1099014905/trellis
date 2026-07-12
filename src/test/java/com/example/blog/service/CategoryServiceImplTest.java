package com.example.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.blog.common.dto.CategoryRequest;
import com.example.blog.common.dto.CategoryResponse;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.entity.Article;
import com.example.blog.entity.Category;
import com.example.blog.mapper.ArticleMapper;
import com.example.blog.mapper.CategoryMapper;
import com.example.blog.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ArticleMapper articleMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Tech");
        sampleCategory.setDescription("Technology articles");
    }

    @Test
    void getById_Success() {
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(articleMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        CategoryResponse response = categoryService.getById(1L);

        assertNotNull(response);
        assertEquals("Tech", response.getName());
        assertEquals(5, response.getArticleCount());
    }

    @Test
    void getById_NotFound() {
        when(categoryMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> categoryService.getById(999L));
    }

    @Test
    void listAll_Success() {
        Category cat2 = new Category();
        cat2.setId(2L);
        cat2.setName("Life");

        when(categoryMapper.selectList(null)).thenReturn(Arrays.asList(sampleCategory, cat2));
        when(articleMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        List<CategoryResponse> result = categoryService.listAll();

        assertEquals(2, result.size());
        assertEquals("Tech", result.get(0).getName());
        assertEquals("Life", result.get(1).getName());
    }

    @Test
    void create_Success() {
        when(categoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(categoryMapper.insert(any(Category.class))).thenReturn(1);
        when(articleMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        CategoryRequest request = new CategoryRequest();
        request.setName("DevOps");
        request.setDescription("DevOps articles");

        CategoryResponse response = categoryService.create(request);

        assertNotNull(response);
        assertEquals("DevOps", response.getName());
    }

    @Test
    void create_DuplicateName() {
        when(categoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        CategoryRequest request = new CategoryRequest();
        request.setName("Tech");

        assertThrows(BusinessException.class, () -> categoryService.create(request));
    }

    @Test
    void delete_Success() {
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(articleMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        categoryService.delete(1L);

        verify(categoryMapper).deleteById(1L);
    }

    @Test
    void delete_HasArticles() {
        when(categoryMapper.selectById(1L)).thenReturn(sampleCategory);
        when(articleMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);

        assertThrows(BusinessException.class, () -> categoryService.delete(1L));
        verify(categoryMapper, never()).deleteById(any(java.io.Serializable.class));
    }
}
