package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.blog.common.dto.TagRequest;
import com.example.blog.common.dto.TagResponse;
import com.example.blog.common.exception.BusinessException;
import com.example.blog.common.exception.ErrorCode;
import com.example.blog.entity.ArticleTag;
import com.example.blog.entity.Tag;
import com.example.blog.mapper.ArticleTagMapper;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.TagService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Override
    public List<TagResponse> listAll() {
        List<Tag> tags = tagMapper.selectList(null);
        return tags.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TagResponse getById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "标签不存在");
        }
        return convertToResponse(tag);
    }

    @Override
    public TagResponse create(TagRequest request) {
        // Check if name already exists
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getName, request.getName());
        if (tagMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "标签名称已存在");
        }

        Tag tag = new Tag();
        tag.setName(request.getName());
        tagMapper.insert(tag);
        return convertToResponse(tag);
    }

    @Override
    public void delete(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "标签不存在");
        }

        // Delete all article-tag associations first
        LambdaQueryWrapper<ArticleTag> articleTagWrapper = new LambdaQueryWrapper<>();
        articleTagWrapper.eq(ArticleTag::getTagId, id);
        articleTagMapper.delete(articleTagWrapper);

        tagMapper.deleteById(id);
    }

    private TagResponse convertToResponse(Tag tag) {
        // Count articles with this tag
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getTagId, tag.getId());
        long articleCount = articleTagMapper.selectCount(wrapper);

        TagResponse response = new TagResponse();
        BeanUtils.copyProperties(tag, response);
        response.setArticleCount(articleCount);
        return response;
    }
}
