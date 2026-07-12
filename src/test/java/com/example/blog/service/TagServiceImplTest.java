package com.example.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.blog.common.dto.TagRequest;
import com.example.blog.common.dto.TagResponse;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Tag;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.impl.TagServiceImpl;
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
class TagServiceImplTest {

    @Mock
    private TagMapper tagMapper;

    @Mock
    private ArticleTagMapper articleTagMapper;

    @InjectMocks
    private TagServiceImpl tagService;

    private Tag sampleTag;

    @BeforeEach
    void setUp() {
        sampleTag = new Tag();
        sampleTag.setId(1L);
        sampleTag.setName("Java");
    }

    @Test
    void getById_Success() {
        when(tagMapper.selectById(1L)).thenReturn(sampleTag);
        when(articleTagMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);

        TagResponse response = tagService.getById(1L);

        assertNotNull(response);
        assertEquals("Java", response.getName());
        assertEquals(3, response.getArticleCount());
    }

    @Test
    void getById_NotFound() {
        when(tagMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> tagService.getById(999L));
    }

    @Test
    void listAll_Success() {
        Tag tag2 = new Tag();
        tag2.setId(2L);
        tag2.setName("Python");

        when(tagMapper.selectList(null)).thenReturn(Arrays.asList(sampleTag, tag2));
        when(articleTagMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        List<TagResponse> result = tagService.listAll();

        assertEquals(2, result.size());
        assertEquals("Java", result.get(0).getName());
        assertEquals("Python", result.get(1).getName());
    }

    @Test
    void create_Success() {
        when(tagMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(tagMapper.insert(any(Tag.class))).thenReturn(1);
        when(articleTagMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        TagRequest request = new TagRequest();
        request.setName("Go");

        TagResponse response = tagService.create(request);

        assertNotNull(response);
        assertEquals("Go", response.getName());
    }

    @Test
    void create_DuplicateName() {
        when(tagMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        TagRequest request = new TagRequest();
        request.setName("Java");

        assertThrows(BusinessException.class, () -> tagService.create(request));
    }

    @Test
    void delete_Success() {
        when(tagMapper.selectById(1L)).thenReturn(sampleTag);

        tagService.delete(1L);

        verify(articleTagMapper).delete(any(LambdaQueryWrapper.class));
        verify(tagMapper).deleteById(1L);
    }

    @Test
    void delete_NotFound() {
        when(tagMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> tagService.delete(999L));
    }
}
