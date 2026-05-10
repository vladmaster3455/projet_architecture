package sn.polytech.actualites.web.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sn.polytech.actualites.domain.entity.Article;
import sn.polytech.actualites.service.ArticleService;
import sn.polytech.actualites.service.CategoryService;

@Controller
@RequestMapping("/editor/articles")
public class EditorArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public EditorArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("articles", articleService.findLatest(page));
        return "editor/articles/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("article", new Article());
        loadFormData(model);
        return "editor/articles/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Article article, BindingResult result, @RequestParam Long categoryId, Model model) {
        if (result.hasErrors()) {
            loadFormData(model);
            return "editor/articles/form";
        }
        articleService.save(article, categoryId);
        return "redirect:/editor/articles";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.findById(id));
        loadFormData(model);
        return "editor/articles/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Article article, BindingResult result,
                         @RequestParam Long categoryId, Model model) {
        if (result.hasErrors()) {
            loadFormData(model);
            return "editor/articles/form";
        }
        article.setId(id);
        articleService.save(article, categoryId);
        return "redirect:/editor/articles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/editor/articles";
    }

    private void loadFormData(Model model) {
        model.addAttribute("categories", categoryService.findAll());
    }
}
