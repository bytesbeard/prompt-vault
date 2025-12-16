package com.promptvault.dto;

import com.promptvault.entity.Prompt;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class PromptSummaryDto {
    
    private Long id;
    private String title;
    private String description;
    private Integer currentVersion;
    private List<String> tags;
    private Instant createdAt;
    private Instant updatedAt;
    
    public PromptSummaryDto() {}
    
    public static PromptSummaryDto from(Prompt prompt) {
        PromptSummaryDto dto = new PromptSummaryDto();
        dto.id = prompt.getId();
        dto.title = prompt.getTitle();
        dto.description = prompt.getDescription();
        dto.currentVersion = prompt.getCurrentVersion();
        dto.createdAt = prompt.getCreatedAt();
        dto.updatedAt = prompt.getUpdatedAt();
        
        if (prompt.getTags() != null) {
            dto.tags = prompt.getTags().stream()
                    .map(tag -> tag.getName())
                    .collect(Collectors.toList());
        }
        
        return dto;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getCurrentVersion() {
        return currentVersion;
    }
    
    public void setCurrentVersion(Integer currentVersion) {
        this.currentVersion = currentVersion;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public Instant getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
