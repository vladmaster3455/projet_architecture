package sn.polytech.actualites.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sn.polytech.actualites.service.ArticleService;

@Controller
public class HomeController {

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("articles", articleService.findLatest(page));
        model.addAttribute("sectionTitle", "Dernieres actualites");
        model.addAttribute("activeCategoryId", null);
        return "home/index";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}
