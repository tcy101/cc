package com.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final UserService userService;
    private final CommentService commentService;
    private final LikeService likeService;
    private final FavoriteService favoriteService;
    private final NotificationService notificationService;

    public ArticleController(ArticleService articleService, UserService userService,
                             CommentService commentService, LikeService likeService,
                             FavoriteService favoriteService, NotificationService notificationService) {
        this.articleService = articleService;
        this.userService = userService;
        this.commentService = commentService;
        this.likeService = likeService;
        this.favoriteService = favoriteService;
        this.notificationService = notificationService;
    }

    private User currentUser(Authentication auth) {
        return userService.findByUsername(auth.getName());
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(required = false) String category,
                        Model model, Authentication auth) {
        IPage<Article> articlePage = articleService.findPublished(page, 10, category);
        User user = currentUser(auth);
        Map<Long, Long> likeCounts = new HashMap<>();
        Map<Long, Long> favCounts = new HashMap<>();
        for (Article a : articlePage.getRecords()) {
            likeCounts.put(a.getId(), likeService.countByArticle(a.getId()));
            favCounts.put(a.getId(), favoriteService.countByArticle(a.getId()));
        }
        model.addAttribute("articles", articlePage.getRecords());
        model.addAttribute("likeCounts", likeCounts);
        model.addAttribute("favCounts", favCounts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articlePage.getPages());
        model.addAttribute("categories", articleService.getCategories());
        model.addAttribute("currentCategory", category != null ? category : "");
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "index";
    }

    @GetMapping("/article/{id}")
    public String detail(@PathVariable Long id, Model model, Authentication auth) {
        Article article = articleService.findById(id);
        if (article == null) return "redirect:/";
        User currentUser = currentUser(auth);
        User author = userService.findById(article.getAuthorId());

        List<Comment> allComments = commentService.findByArticle(id);
        List<Comment> topComments = allComments.stream()
            .filter(c -> c.getParentId() == null).collect(Collectors.toList());
        Map<Long, List<Comment>> replies = allComments.stream()
            .filter(c -> c.getParentId() != null)
            .collect(Collectors.groupingBy(Comment::getParentId));

        model.addAttribute("article", article);
        model.addAttribute("author", author);
        model.addAttribute("comments", topComments);
        model.addAttribute("replies", replies);
        model.addAttribute("liked", likeService.isLiked(id, currentUser.getId()));
        model.addAttribute("likeCount", likeService.countByArticle(id));
        model.addAttribute("favorited", favoriteService.isFavorited(id, currentUser.getId()));
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser.getId()));
        return "article-detail";
    }

    @GetMapping("/article/write")
    public String writeForm(Model model, Authentication auth) {
        model.addAttribute("categories", articleService.getCategories());
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser(auth).getId()));
        return "article-write";
    }

    @PostMapping("/article/write")
    public String write(@RequestParam String title, @RequestParam String content,
                        @RequestParam String category, Authentication auth) {
        Article article = articleService.create(title, content, category, currentUser(auth));
        return "redirect:/article/" + article.getId();
    }

    @GetMapping("/article/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        Article article = articleService.findById(id);
        User user = currentUser(auth);
        if (!article.getAuthorId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            return "redirect:/article/" + id;
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", articleService.getCategories());
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "article-write";
    }

    @PostMapping("/article/{id}/edit")
    public String edit(@PathVariable Long id, @RequestParam String title, @RequestParam String content,
                       @RequestParam String category) {
        articleService.update(id, title, content, category);
        return "redirect:/article/" + id;
    }

    @PostMapping("/article/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, HttpServletRequest request) {
        Article article = articleService.findById(id);
        User user = currentUser(auth);
        if (article.getAuthorId().equals(user.getId()) || "ADMIN".equals(user.getRole())) {
            articleService.delete(id);
        }
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.contains("/article/" + id)) {
            return "redirect:" + referer;
        }
        return "redirect:/my-articles";
    }

    @GetMapping("/my-articles")
    public String myArticles(Model model, Authentication auth) {
        User user = currentUser(auth);
        model.addAttribute("articles", articleService.findByAuthor(user.getId()));
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "my-articles";
    }
}
