package com.promptvault.controller.api;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.service.DiffService;
import com.promptvault.service.PromptService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/prompts")
public class PromptApiController {

    private final PromptService promptService;
    private final DiffService diffService;

    public PromptApiController(PromptService promptService, DiffService diffService) {
        this.promptService = promptService;
        this.diffService = diffService;
    }

    @GetMapping
    public ResponseEntity<List<Prompt>> getAllPrompts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Set<Long> tagIds) {
        
        List<Prompt> prompts;
        if (search != null && !search.isBlank()) {
            prompts = promptService.searchPrompts(search);
        } else if (tagIds != null && !tagIds.isEmpty()) {
            prompts = promptService.getPromptsByTagIds(tagIds);
        } else {
            prompts = promptService.getAllPrompts();
        }
        return ResponseEntity.ok(prompts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prompt> getPromptById(@PathVariable Long id) {
        return promptService.getPromptById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Prompt> createPrompt(@RequestBody PromptRequest request) {
        Prompt prompt = promptService.createPrompt(
                request.getTitle(),
                request.getContent(),
                request.getDescription(),
                request.getTagIds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(prompt);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Prompt> updatePrompt(
            @PathVariable Long id,
            @RequestBody PromptRequest request) {
        
        return promptService.getPromptById(id)
                .map(existingPrompt -> {
                    Prompt updated = promptService.updatePrompt(
                            id,
                            request.getTitle(),
                            request.getContent(),
                            request.getDescription(),
                            request.getTagIds(),
                            request.getChangeNote()
                    );
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePrompt(@PathVariable Long id) {
        if (promptService.getPromptById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        promptService.deletePrompt(id);
        return ResponseEntity.ok(Map.of("message", "Prompt deleted successfully"));
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<PromptVersion>> getPromptVersions(@PathVariable Long id) {
        if (promptService.getPromptById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(promptService.getVersionHistory(id));
    }

    @GetMapping("/{id}/versions/{versionNumber}")
    public ResponseEntity<PromptVersion> getPromptVersion(
            @PathVariable Long id,
            @PathVariable Integer versionNumber) {
        
        return promptService.getVersion(id, versionNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/rollback/{versionNumber}")
    public ResponseEntity<Prompt> rollbackToVersion(
            @PathVariable Long id,
            @PathVariable Integer versionNumber) {
        
        try {
            Prompt rolledBack = promptService.rollbackToVersion(id, versionNumber);
            return ResponseEntity.ok(rolledBack);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/diff")
    public ResponseEntity<DiffResponse> getDiff(
            @PathVariable Long id,
            @RequestParam Integer fromVersion,
            @RequestParam Integer toVersion) {
        
        var from = promptService.getVersion(id, fromVersion);
        var to = promptService.getVersion(id, toVersion);
        
        if (from.isEmpty() || to.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        String diff = diffService.generateDiff(from.get().getContent(), to.get().getContent());
        return ResponseEntity.ok(new DiffResponse(fromVersion, toVersion, diff));
    }

    @PostMapping("/{id}/copy")
    public ResponseEntity<CopyResponse> copyPromptWithVariables(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> variables) {
        
        return promptService.getPromptById(id)
                .map(prompt -> {
                    String content = prompt.getContent();
                    if (variables != null) {
                        for (Map.Entry<String, String> entry : variables.entrySet()) {
                            content = content.replace("{{" + entry.getKey() + "}}", entry.getValue());
                        }
                    }
                    return ResponseEntity.ok(new CopyResponse(content));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    public static class PromptRequest {
        private String title;
        private String content;
        private String description;
        private Set<Long> tagIds;
        private String changeNote;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Set<Long> getTagIds() {
            return tagIds;
        }

        public void setTagIds(Set<Long> tagIds) {
            this.tagIds = tagIds;
        }

        public String getChangeNote() {
            return changeNote;
        }

        public void setChangeNote(String changeNote) {
            this.changeNote = changeNote;
        }
    }

    public static class DiffResponse {
        private final Integer fromVersion;
        private final Integer toVersion;
        private final String diff;

        public DiffResponse(Integer fromVersion, Integer toVersion, String diff) {
            this.fromVersion = fromVersion;
            this.toVersion = toVersion;
            this.diff = diff;
        }

        public Integer getFromVersion() {
            return fromVersion;
        }

        public Integer getToVersion() {
            return toVersion;
        }

        public String getDiff() {
            return diff;
        }
    }

    public static class CopyResponse {
        private final String content;

        public CopyResponse(String content) {
            this.content = content;
        }

        public String getContent() {
            return content;
        }
    }
}
