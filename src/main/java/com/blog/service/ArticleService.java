package com.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Article;
import com.blog.entity.User;
import com.blog.mapper.ArticleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleMapper articleMapper;
    private final CategoryService categoryService;

    public ArticleService(ArticleMapper articleMapper, CategoryService categoryService) {
        this.articleMapper = articleMapper;
        this.categoryService = categoryService;
    }

    public List<String> getCategories() {
        return categoryService.listNames();
    }

    public Article create(String title, String content, String category, User author) {
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setCategory(category != null ? category : "其他");
        article.setAuthorId(author.getId());
        article.setStatus("ADMIN".equals(author.getRole()) ? "PUBLISHED" : "PENDING");
        articleMapper.insert(article);
        return article;
    }

    public Article update(Long id, String title, String content, String category) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            article.setTitle(title);
            article.setContent(content);
            article.setCategory(category != null ? category : "其他");
            article.setStatus("PENDING");
            articleMapper.updateById(article);
        }
        return article;
    }

    public void delete(Long id) {
        articleMapper.deleteById(id);
    }

    public Article findById(Long id) {
        return articleMapper.selectById(id);
    }

    public IPage<Article> findPublished(int page, int size, String category) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
            .eq(Article::getStatus, "PUBLISHED")
            .eq(category != null && !category.isEmpty(), Article::getCategory, category)
            .orderByDesc(Article::getCreatedAt);
        return articleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Article> findByAuthor(Long authorId) {
        return articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getAuthorId, authorId)
                .orderByDesc(Article::getCreatedAt)
        );
    }

    public List<Article> findPending() {
        return articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, "PENDING")
                .orderByAsc(Article::getCreatedAt)
        );
    }

    public void approve(Long id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            article.setStatus("PUBLISHED");
            articleMapper.updateById(article);
        }
    }

    public void reject(Long id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            article.setStatus("REJECTED");
            articleMapper.updateById(article);
        }
    }
}
