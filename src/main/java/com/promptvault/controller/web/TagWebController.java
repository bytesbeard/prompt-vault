package com.promptvault.controller.web;

import com.promptvault.entity.Tag;
import com.promptvault.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/tags")
public class TagWebController {

    private final TagService tagService;

    public TagWebController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String listTags(Model model) {
        List<Tag> tags = tagService.findAll();
        List<Tag> rootTags = tagService.findRootTags();
        model.addAttribute("tags", tags);
        model.addAttribute("rootTags", rootTags);
        return "tags/list";
    }

    @GetMapping("/tree")
    public String tagTree(Model model) {
        List<Tag> rootTags = tagService.findRootTags();
        model.addAttribute("rootTags", rootTags);
        return "tags/tree :: tag-tree";
    }

    @GetMapping("/new")
    public String newTagForm(Model model) {
        model.addAttribute("tag", new Tag());
        model.addAttribute("allTags", tagService.findAll());
        return "tags/form";
    }

    @PostMapping
    public String createTag(
            @RequestParam String name,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Long parentId) {
        
        tagService.create(name, color, parentId);
        return "redirect:/tags";
    }

    @GetMapping("/{id}/edit")
    public String editTagForm(@PathVariable Long id, Model model) {
        Tag tag = tagService.findById(id);
        List<Tag> allTags = tagService.findAll().stream()
                .filter(t -> !t.getId().equals(id))
                .toList();
        
        model.addAttribute("tag", tag);
        model.addAttribute("allTags", allTags);
        return "tags/form";
    }

    @PostMapping("/{id}")
    public String updateTag(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Long parentId) {
        
        tagService.update(id, name, color, parentId);
        return "redirect:/tags";
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public String deleteTag(@PathVariable Long id) {
        tagService.delete(id);
        return "";
    }

    @GetMapping("/{id}/children")
    public String getChildren(@PathVariable Long id, Model model) {
        Tag tag = tagService.findById(id);
        model.addAttribute("children", tag.getChildren());
        return "tags/tree :: children-list";
    }
}
