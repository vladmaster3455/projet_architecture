package sn.polytech.actualites.rest.controller;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sn.polytech.actualites.dto.ArticleDto;
import sn.polytech.actualites.service.ArticleService;
import sn.polytech.actualites.service.CategoryService;

@RestController
@RequestMapping(value = "/api", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class ArticleRestController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleRestController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping("/articles")
    public List<ArticleDto> articles() {
        return articleService.findAllForApi().stream().map(articleService::toDto).toList();
    }

    @GetMapping("/categories/articles")
    public List<CategoryArticlesResponse> articlesByCategories() {
        return categoryService.findAll().stream()
                .map(category -> new CategoryArticlesResponse(
                        category.getId(),
                        category.getName(),
                        articleService.findByCategoryForApi(category.getId()).stream().map(articleService::toDto).toList()))
                .toList();
    }

    @GetMapping("/categories/{id}/articles")
    public CategoryArticlesResponse articlesByCategory(@PathVariable Long id) {
        var category = categoryService.findById(id);
        return new CategoryArticlesResponse(
                category.getId(),
                category.getName(),
                articleService.findByCategoryForApi(id).stream().map(articleService::toDto).toList());
    }

    public record CategoryArticlesResponse(Long categoryId, String categoryName, List<ArticleDto> articles) {
    }
}
