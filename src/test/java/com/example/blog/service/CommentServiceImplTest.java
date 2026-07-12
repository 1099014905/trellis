package com.example.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.dto.CommentRequest;
import com.example.blog.common.dto.CommentResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.entity.Comment;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.service.impl.CommentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Comment sampleComment;

    @BeforeEach
    void setUp() {
        sampleComment = new Comment();
        sampleComment.setId(1L);
        sampleComment.setArticleId(1L);
        sampleComment.setNickname("张三");
        sampleComment.setContent("好文章！");
        sampleComment.setStatus("PENDING");
    }

    @Test
    void createComment_Success() {
        CommentRequest request = new CommentRequest();
        request.setNickname("张三");
        request.setContent("好文章！");

        when(commentMapper.insert(any(Comment.class))).thenAnswer(inv -> {
            Comment c = inv.getArgument(0);
            c.setId(1L);
            return 1;
        });

        CommentResponse response = commentService.createComment(1L, request);

        assertNotNull(response);
        assertEquals("张三", response.getNickname());
        assertEquals("好文章！", response.getContent());
        assertEquals("PENDING", response.getStatus());
        verify(commentMapper).insert(any(Comment.class));
    }

    @Test
    void getArticleComments_OnlyApproved() {
        sampleComment.setStatus("APPROVED");
        Page<Comment> page = new Page<>(1, 20);
        page.setRecords(Collections.singletonList(sampleComment));
        page.setTotal(1);

        when(commentMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(page);

        PageResult<CommentResponse> result = commentService.getArticleComments(1L, 1, 20);

        assertEquals(1, result.getTotal());
        assertEquals("好文章！", result.getRecords().get(0).getContent());
    }

    @Test
    void approveComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(sampleComment);

        CommentResponse response = commentService.approveComment(1L);

        assertEquals("APPROVED", response.getStatus());
        verify(commentMapper).updateById(any(Comment.class));
    }

    @Test
    void approveComment_NotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> commentService.approveComment(999L));
    }

    @Test
    void deleteComment_Success() {
        when(commentMapper.selectById(1L)).thenReturn(sampleComment);

        commentService.deleteComment(1L);

        verify(commentMapper).deleteById(1L);
    }

    @Test
    void deleteComment_NotFound() {
        when(commentMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> commentService.deleteComment(999L));
    }
}
