package com.example.blog.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleListResponse {

    private Long id;
    private String title;
    private String summary;
    private Long categoryId;
    private String categoryName;
    private Long authorId;
    private String authorName;
    private List<TagResponse> tags;
    private String status;
    private LocalDateTime createdAt;
}
