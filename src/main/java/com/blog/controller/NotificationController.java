package com.blog.controller;

import com.blog.entity.Notification;
import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;
    private final ArticleService articleService;

    public NotificationController(NotificationService notificationService,
                                  UserService userService, ArticleService articleService) {
        this.notificationService = notificationService;
        this.userService = userService;
        this.articleService = articleService;
    }

    @GetMapping("/notifications")
    public String list(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        List<Notification> notifications = notificationService.findByUser(user.getId());

        Map<Long, User> senderMap = new HashMap<>();
        for (Notification n : notifications) {
            senderMap.putIfAbsent(n.getSenderId(), userService.findById(n.getSenderId()));
        }

        model.addAttribute("notifications", notifications);
        model.addAttribute("senders", senderMap);
        model.addAttribute("typeLabels", Map.of("LIKE", "点赞", "FAVORITE", "收藏", "COMMENT", "评论"));
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getId()));
        return "notifications";
    }

    @PostMapping("/notification/{id}/read")
    public String markRead(@PathVariable Long id) {
        notificationService.markRead(id);
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        notificationService.markAllRead(user.getId());
        return "redirect:/notifications";
    }
}
