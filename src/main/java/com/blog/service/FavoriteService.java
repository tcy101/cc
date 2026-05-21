package com.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Favorite;
import com.blog.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;

    public FavoriteService(FavoriteMapper favoriteMapper) {
        this.favoriteMapper = favoriteMapper;
    }

    public boolean toggle(Long articleId, Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getArticleId, articleId)
            .eq(Favorite::getUserId, userId);
        Favorite existing = favoriteMapper.selectOne(wrapper);
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
            return false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setArticleId(articleId);
            favorite.setUserId(userId);
            favoriteMapper.insert(favorite);
            return true;
        }
    }

    public boolean isFavorited(Long articleId, Long userId) {
        return favoriteMapper.selectCount(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getArticleId, articleId)
                .eq(Favorite::getUserId, userId)
        ) > 0;
    }

    public List<Favorite> findByUser(Long userId) {
        return favoriteMapper.selectList(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt)
        );
    }

    public long countByArticle(Long articleId) {
        return favoriteMapper.selectCount(
            new LambdaQueryWrapper<Favorite>().eq(Favorite::getArticleId, articleId));
    }
}
