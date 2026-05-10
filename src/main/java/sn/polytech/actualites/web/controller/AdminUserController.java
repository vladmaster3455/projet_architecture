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
import sn.polytech.actualites.domain.entity.Role;
import sn.polytech.actualites.dto.UserDto;
import sn.polytech.actualites.service.UserService;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("userForm", new UserDto());
        model.addAttribute("roles", Role.values());
        return "admin/users/index";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") UserDto userForm, BindingResult result, Model model) {
        if (result.hasErrors()) {
            loadData(model);
            return "admin/users/index";
        }
        userService.create(userForm);
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        loadData(model);
        model.addAttribute("userForm", userService.toDto(userService.findById(id)));
        return "admin/users/index";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("userForm") UserDto userForm,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            loadData(model);
            return "admin/users/index";
        }
        userService.update(id, userForm);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin/users";
    }

    private void loadData(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", Role.values());
    }
}
