package com.blog.controller;

import com.blog.entity.User;
import com.blog.service.*;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final CategoryService categoryService;

    public AdminController(ArticleService articleService, UserService userService,
                           NotificationService notificationService, CategoryService categoryService) {
        this.articleService = articleService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.categoryService = categoryService;
    }

    private User currentUser(Authentication auth) {
        return userService.findByUsername(auth.getName());
    }

    @GetMapping("/articles")
    public String pendingArticles(Model model, Authentication auth) {
        model.addAttribute("articles", articleService.findPending());
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser(auth).getId()));
        return "admin/articles";
    }

    @PostMapping("/article/{id}/approve")
    public String approve(@PathVariable Long id) {
        articleService.approve(id);
        return "redirect:/admin/articles";
    }

    @PostMapping("/article/{id}/reject")
    public String reject(@PathVariable Long id) {
        articleService.reject(id);
        return "redirect:/admin/articles";
    }

    @GetMapping("/article/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        model.addAttribute("article", articleService.findById(id));
        model.addAttribute("categories", articleService.getCategories());
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser(auth).getId()));
        return "article-write";
    }

    @PostMapping("/article/{id}/edit")
    public String edit(@PathVariable Long id, @RequestParam String title, @RequestParam String content,
                       @RequestParam String category) {
        articleService.update(id, title, content, category);
        return "redirect:/article/" + id;
    }

    @PostMapping("/article/{id}/delete")
    public String delete(@PathVariable Long id, HttpServletRequest request) {
        articleService.delete(id);
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.contains("/article/" + id)) {
            return "redirect:" + referer;
        }
        return "redirect:/admin/articles";
    }

    @GetMapping("/users")
    public String users(Model model, Authentication auth) {
        model.addAttribute("users", userService.listAll());
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser(auth).getId()));
        return "admin/users";
    }

    @PostMapping("/user/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateRole(id, role);
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String categories(Model model, Authentication auth) {
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("unreadCount", notificationService.unreadCount(currentUser(auth).getId()));
        return "admin/categories";
    }

    @PostMapping("/category/add")
    public String addCategory(@RequestParam String name, RedirectAttributes ra) {
        try {
            categoryService.add(name);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/category/{id}/rename")
    public String renameCategory(@PathVariable Long id, @RequestParam String name, RedirectAttributes ra) {
        try {
            categoryService.rename(id, name);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/category/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        try {
            categoryService.delete(id);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
