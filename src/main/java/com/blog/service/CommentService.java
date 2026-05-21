package com.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Comment;
import com.blog.mapper.CommentMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public Comment addComment(Long articleId, Long userId, String content, Long parentId) {
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);
        commentMapper.insert(comment);
        return comment;
    }

    public List<Comment> findByArticle(Long articleId) {
        return commentMapper.selectList(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .orderByAsc(Comment::getCreatedAt)
        );
    }

    public Map<Long, List<Comment>> findRepliesByParentIds(List<Long> parentIds) {
        if (parentIds.isEmpty()) return Map.of();
        List<Comment> replies = commentMapper.selectList(
            new LambdaQueryWrapper<Comment>().in(Comment::getParentId, parentIds)
        );
        return replies.stream().collect(Collectors.groupingBy(Comment::getParentId));
    }
}
