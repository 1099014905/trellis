package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.dto.CommentRequest;
import com.example.blog.common.dto.CommentResponse;
import com.example.blog.common.dto.PageResult;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.common.exception.ErrorCode;
import com.example.blog.entity.Comment;
import com.example.blog.mapper.CommentMapper;
import com.example.blog.service.CommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public PageResult<CommentResponse> getArticleComments(Long articleId, int page, int size) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
               .eq(Comment::getStatus, "APPROVED")
               .orderByDesc(Comment::getCreatedAt);

        IPage<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(commentPage.convert(this::convertToResponse));
    }

    @Override
    public CommentResponse createComment(Long articleId, CommentRequest request) {
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setNickname(request.getNickname().trim());
        comment.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        comment.setContent(request.getContent().trim());
        comment.setStatus("PENDING");

        commentMapper.insert(comment);
        return convertToResponse(comment);
    }

    @Override
    public PageResult<CommentResponse> getAdminComments(int page, int size, Long articleId, String status) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (articleId != null) {
            wrapper.eq(Comment::getArticleId, articleId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Comment::getStatus, status);
        }
        wrapper.orderByDesc(Comment::getCreatedAt);

        IPage<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(commentPage.convert(this::convertToResponse));
    }

    @Override
    public CommentResponse approveComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        comment.setStatus("APPROVED");
        commentMapper.updateById(comment);
        return convertToResponse(comment);
    }

    @Override
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        commentMapper.deleteById(id);
    }

    @Override
    public long countByArticleId(Long articleId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
               .eq(Comment::getStatus, "APPROVED");
        return commentMapper.selectCount(wrapper);
    }

    private CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        BeanUtils.copyProperties(comment, response);
        return response;
    }
}
