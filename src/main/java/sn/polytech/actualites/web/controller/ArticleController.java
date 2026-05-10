package sn.polytech.actualites.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import sn.polytech.actualites.service.ArticleService;
import sn.polytech.actualites.service.CategoryService;

@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping("/articles/{id}")
    public String show(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.findById(id));
        return "article/show";
    }

    @GetMapping("/categories/{id}/articles")
    public String byCategory(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, Model model) {
        var category = categoryService.findById(id);
        model.addAttribute("articles", articleService.findByCategory(id, page));
        model.addAttribute("sectionTitle", "Articles - " + category.getName());
        model.addAttribute("activeCategoryId", id);
        model.addAttribute("category", category);
        return "home/index";
    }
}
