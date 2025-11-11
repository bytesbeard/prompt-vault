package com.promptvault.controller.web;

import com.promptvault.service.PromptService;
import com.promptvault.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PromptService promptService;
    private final TagService tagService;

    public HomeController(PromptService promptService, TagService tagService) {
        this.promptService = promptService;
        this.tagService = tagService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("promptCount", promptService.findAll().size());
        model.addAttribute("tagCount", tagService.findAll().size());
        model.addAttribute("recentPrompts", promptService.findRecent(5));
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
