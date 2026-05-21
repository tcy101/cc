package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.Favorite;
import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final ArticleService articleService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final LeaderboardService leaderboardService;

    public FavoriteController(FavoriteService favoriteService, ArticleService articleService,
                              UserService userService, NotificationService notificationService,
                              LeaderboardService leaderboardService) {
        this.favoriteService = favoriteService;
        this.articleService = articleService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping("/article/{id}/favorite")
    public String toggleFavorite(@PathVariable Long id, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        boolean favorited = favoriteService.toggle(id, user.getId());

        Article article = articleService.findById(id);
        if (favorited) {
            notificationService.create(article.getAuthorId(), user.getId(), "FAVORITE", id);
            leaderboardService.addScore(article.getAuthorId(), "FAVORITE");
        } else {
            leaderboardService.deductScore(article.getAuthorId(), "FAVORITE");
        }
        return "redirect:/article/" + id;
    }

    @GetMapping("/my-favorites")
    public String myFavorites(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        List<Favorite> favorites = favoriteService.findByUser(user.getId());
        List<Article> articles = new ArrayList<>();
        for (Favorite fav : favorites) {
            Article article = articleService.findById(fav.getArticleId());
            if (article != null) articles.add(article);
        }
        model.addAttribute("articles", articles);
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "my-favorites";
    }
}
