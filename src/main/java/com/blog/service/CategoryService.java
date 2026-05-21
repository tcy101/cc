package com.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final ArticleMapper articleMapper;

    public CategoryService(CategoryMapper categoryMapper, ArticleMapper articleMapper) {
        this.categoryMapper = categoryMapper;
        this.articleMapper = articleMapper;
    }

    public List<Category> listAll() {
        List<Category> all = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getId));
        List<Category> result = new ArrayList<>();
        Category other = null;
        for (Category c : all) {
            if ("其他".equals(c.getName())) {
                other = c;
            } else {
                result.add(c);
            }
        }
        if (other != null) result.add(other);
        return result;
    }

    public List<String> listNames() {
        return listAll().stream().map(Category::getName).toList();
    }

    public Category add(String name) {
        if (categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getName, name)) > 0) {
            throw new RuntimeException("分类已存在");
        }
        Category category = new Category();
        category.setName(name);
        categoryMapper.insert(category);
        return category;
    }

    @Transactional
    public void rename(Long id, String newName) {
        if (categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getName, newName)) > 0) {
            throw new RuntimeException("分类名已存在");
        }
        Category category = categoryMapper.selectById(id);
        if (category != null) {
            String oldName = category.getName();
            category.setName(newName);
            categoryMapper.updateById(category);
            articleMapper.update(null,
                new LambdaUpdateWrapper<Article>()
                    .eq(Article::getCategory, oldName)
                    .set(Article::getCategory, newName));
        }
    }

    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category != null && !"其他".equals(category.getName())) {
            categoryMapper.deleteById(id);
        }
    }
}
