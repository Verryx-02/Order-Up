package com.orderup.web.menu;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MenuController {

    private final MenuClient menuClient;

    public MenuController(MenuClient menuClient) {
        this.menuClient = menuClient;
    }

    @GetMapping("/menu")
    public String menu(Model model) {
        model.addAttribute("dishes", menuClient.getDishes());
        return "menu";
    }
}