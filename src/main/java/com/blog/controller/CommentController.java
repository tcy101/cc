package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class CommentController {

    private final CommentService commentService;
    private final ArticleService articleService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final LeaderboardService leaderboardService;

    public CommentController(CommentService commentService, ArticleService articleService,
                             UserService userService, NotificationService notificationService,
                             LeaderboardService leaderboardService) {
        this.commentService = commentService;
        this.articleService = articleService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping("/article/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             @RequestParam(required = false) Long parentId,
                             Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        commentService.addComment(id, user.getId(), content, parentId);

        Article article = articleService.findById(id);
        notificationService.create(article.getAuthorId(), user.getId(), "COMMENT", id);
        leaderboardService.addScore(article.getAuthorId(), "COMMENT");
        return "redirect:/article/" + id;
    }
}
