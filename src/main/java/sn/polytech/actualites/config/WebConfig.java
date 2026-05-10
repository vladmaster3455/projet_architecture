package sn.polytech.actualites.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sn.polytech.actualites.service.CategoryService;

@ControllerAdvice(basePackages = "sn.polytech.actualites.web.controller")
public class WebConfig {

    private final CategoryService categoryService;

    public WebConfig(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ModelAttribute("menuCategories")
    public Object menuCategories() {
        return categoryService.findAll();
    }
}
