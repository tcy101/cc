package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.Like;
import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class LikeController {

    private final LikeService likeService;
    private final ArticleService articleService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final LeaderboardService leaderboardService;

    public LikeController(LikeService likeService, ArticleService articleService,
                          UserService userService, NotificationService notificationService,
                          LeaderboardService leaderboardService) {
        this.likeService = likeService;
        this.articleService = articleService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping("/article/{id}/like")
    public String toggleLike(@PathVariable Long id, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        boolean liked = likeService.toggle(id, user.getId());

        Article article = articleService.findById(id);
        if (liked) {
            notificationService.create(article.getAuthorId(), user.getId(), "LIKE", id);
            leaderboardService.addScore(article.getAuthorId(), "LIKE");
        } else {
            leaderboardService.deductScore(article.getAuthorId(), "LIKE");
        }
        return "redirect:/article/" + id;
    }

    @GetMapping("/my-likes")
    public String myLikes(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        List<Like> likes = likeService.findByUser(user.getId());
        List<Article> articles = new ArrayList<>();
        for (Like like : likes) {
            Article article = articleService.findById(like.getArticleId());
            if (article != null) articles.add(article);
        }
        model.addAttribute("articles", articles);
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "my-likes";
    }
}
