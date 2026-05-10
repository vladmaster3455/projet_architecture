package sn.polytech.actualites.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sn.polytech.actualites.service.AuthTokenService;

@Controller
@RequestMapping("/admin/tokens")
public class AdminTokenController {

    private final AuthTokenService authTokenService;

    public AdminTokenController(AuthTokenService authTokenService) {
        this.authTokenService = authTokenService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("tokens", authTokenService.findAll());
        return "admin/tokens/index";
    }

    @PostMapping
    public String create(@RequestParam String label) {
        authTokenService.create(label);
        return "redirect:/admin/tokens";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        authTokenService.delete(id);
        return "redirect:/admin/tokens";
    }
}
