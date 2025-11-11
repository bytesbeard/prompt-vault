package com.promptvault.controller.web;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.entity.Tag;
import com.promptvault.service.DiffService;
import com.promptvault.service.PromptService;
import com.promptvault.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/prompts")
public class PromptWebController {

    private final PromptService promptService;
    private final TagService tagService;
    private final DiffService diffService;

    public PromptWebController(PromptService promptService, TagService tagService, DiffService diffService) {
        this.promptService = promptService;
        this.tagService = tagService;
        this.diffService = diffService;
    }

    @GetMapping
    public String listPrompts(Model model) {
        List<Prompt> prompts = promptService.findAll();
        List<Tag> allTags = tagService.findAll();
        model.addAttribute("prompts", prompts);
        model.addAttribute("allTags", allTags);
        return "prompts/list";
    }

    @GetMapping("/search")
    public String searchPrompts(
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(required = false) List<Long> tagIds,
            Model model) {
        
        List<Prompt> prompts;
        
        if (tagIds != null && !tagIds.isEmpty()) {
            Set<Tag> tags = tagIds.stream()
                    .map(tagService::findById)
                    .collect(Collectors.toSet());
            prompts = promptService.searchByTags(tags);
            
            if (query != null && !query.isBlank()) {
                String lowerQuery = query.toLowerCase();
                prompts = prompts.stream()
                        .filter(p -> p.getTitle().toLowerCase().contains(lowerQuery) ||
                                    p.getContent().toLowerCase().contains(lowerQuery))
                        .collect(Collectors.toList());
            }
        } else if (query != null && !query.isBlank()) {
            prompts = promptService.fuzzySearch(query);
        } else {
            prompts = promptService.findAll();
        }
        
        model.addAttribute("prompts", prompts);
        return "prompts/list :: prompt-list";
    }

    @GetMapping("/new")
    public String newPromptForm(Model model) {
        model.addAttribute("prompt", new Prompt());
        model.addAttribute("allTags", tagService.findAll());
        return "prompts/form";
    }

    @PostMapping
    public String createPrompt(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) List<Long> tagIds) {
        
        Set<Tag> tags = tagIds != null ? 
                tagIds.stream().map(tagService::findById).collect(Collectors.toSet()) :
                Set.of();
        
        promptService.create(title, content, description, tags);
        return "redirect:/prompts";
    }

    @GetMapping("/{id}")
    public String viewPrompt(@PathVariable Long id, Model model) {
        Prompt prompt = promptService.findById(id);
        List<PromptVersion> versions = promptService.getVersionHistory(id);
        
        model.addAttribute("prompt", prompt);
        model.addAttribute("versions", versions);
        return "prompts/view";
    }

    @GetMapping("/{id}/edit")
    public String editPromptForm(@PathVariable Long id, Model model) {
        Prompt prompt = promptService.findById(id);
        model.addAttribute("prompt", prompt);
        model.addAttribute("allTags", tagService.findAll());
        return "prompts/form";
    }

    @PostMapping("/{id}")
    public String updatePrompt(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) List<Long> tagIds) {
        
        Set<Tag> tags = tagIds != null ?
                tagIds.stream().map(tagService::findById).collect(Collectors.toSet()) :
                Set.of();
        
        promptService.update(id, title, content, description, tags);
        return "redirect:/prompts/" + id;
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public String deletePrompt(@PathVariable Long id) {
        promptService.delete(id);
        return "";
    }

    @GetMapping("/{id}/versions/{versionNumber}/diff")
    public String viewVersionDiff(
            @PathVariable Long id,
            @PathVariable Integer versionNumber,
            Model model) {
        
        Prompt prompt = promptService.findById(id);
        PromptVersion version = promptService.getVersion(id, versionNumber);
        
        String currentContent = prompt.getContent();
        String versionContent = version.getContent();
        String diff = diffService.generateDiff(versionContent, currentContent);
        
        model.addAttribute("prompt", prompt);
        model.addAttribute("version", version);
        model.addAttribute("diff", diff);
        
        return "prompts/diff";
    }

    @PostMapping("/{id}/rollback/{versionNumber}")
    public String rollbackToVersion(
            @PathVariable Long id,
            @PathVariable Integer versionNumber) {
        
        promptService.rollbackToVersion(id, versionNumber);
        return "redirect:/prompts/" + id;
    }

    @GetMapping("/{id}/copy")
    public String copyPromptForm(@PathVariable Long id, Model model) {
        Prompt prompt = promptService.findById(id);
        model.addAttribute("prompt", prompt);
        return "prompts/copy :: copy-modal";
    }

    @PostMapping("/{id}/copy")
    @ResponseBody
    public String copyPromptWithVariables(
            @PathVariable Long id,
            @RequestBody(required = false) java.util.Map<String, String> variables) {
        
        return promptService.substituteVariables(id, variables != null ? variables : java.util.Map.of());
    }
}
