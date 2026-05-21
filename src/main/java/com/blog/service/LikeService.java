package com.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Like;
import com.blog.mapper.LikeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LikeService {

    private final LikeMapper likeMapper;

    public LikeService(LikeMapper likeMapper) {
        this.likeMapper = likeMapper;
    }

    public boolean toggle(Long articleId, Long userId) {
        LambdaQueryWrapper<Like> wrapper = new LambdaQueryWrapper<Like>()
            .eq(Like::getArticleId, articleId)
            .eq(Like::getUserId, userId);
        Like existing = likeMapper.selectOne(wrapper);
        if (existing != null) {
            likeMapper.deleteById(existing.getId());
            return false;
        } else {
            Like like = new Like();
            like.setArticleId(articleId);
            like.setUserId(userId);
            likeMapper.insert(like);
            return true;
        }
    }

    public boolean isLiked(Long articleId, Long userId) {
        return likeMapper.selectCount(
            new LambdaQueryWrapper<Like>()
                .eq(Like::getArticleId, articleId)
                .eq(Like::getUserId, userId)
        ) > 0;
    }

    public long countByArticle(Long articleId) {
        return likeMapper.selectCount(
            new LambdaQueryWrapper<Like>().eq(Like::getArticleId, articleId)
        );
    }

    public List<Like> findByUser(Long userId) {
        return likeMapper.selectList(
            new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .orderByDesc(Like::getCreatedAt));
    }
}
