package com.blog.controller;

import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final UserService userService;
    private final NotificationService notificationService;

    public LeaderboardController(LeaderboardService leaderboardService,
                                 UserService userService, NotificationService notificationService) {
        this.leaderboardService = leaderboardService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/leaderboard")
    public String leaderboard(Model model, Authentication auth) {
        List<Map.Entry<Long, Double>> topN = leaderboardService.getTopN(50);
        List<Map<String, Object>> rows = new ArrayList<>();

        // group by score, then sort each group by nickname
        Map<Double, List<User>> byScore = new LinkedHashMap<>();
        for (Map.Entry<Long, Double> entry : topN) {
            User user = userService.findById(entry.getKey());
            if (user != null) {
                byScore.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(user);
            }
        }
        for (List<User> users : byScore.values()) {
            users.sort(Comparator.comparing(User::getNickname));
        }

        int rank = 1;
        for (Map.Entry<Double, List<User>> entry : byScore.entrySet()) {
            for (User user : entry.getValue()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("rank", rank);
                row.put("nickname", user.getNickname());
                row.put("score", entry.getKey().intValue());
                row.put("tied", entry.getValue().size() > 1);
                rows.add(row);
            }
            rank += entry.getValue().size();
        }

        User currentUser = userService.findByUsername(auth.getName());
        model.addAttribute("rows", rows);
        model.addAttribute("myScore", leaderboardService.getScore(currentUser.getId()));
        model.addAttribute("myRank", leaderboardService.getRank(currentUser.getId()));
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser.getId()));
        return "leaderboard";
    }
}
