package com.promptvault.dto;

import jakarta.validation.constraints.Size;

import java.util.Set;

public class UpdatePromptRequest {
    
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    private String content;
    
    private Set<Long> tagIds;
    
    private Boolean archived;
    
    public UpdatePromptRequest() {}
    
    public UpdatePromptRequest(String title, String description, String content, Set<Long> tagIds, Boolean archived) {
        this.title = title;
        this.description = description;
        this.content = content;
        this.tagIds = tagIds;
        this.archived = archived;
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
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Set<Long> getTagIds() {
        return tagIds;
    }
    
    public void setTagIds(Set<Long> tagIds) {
        this.tagIds = tagIds;
    }
    
    public Boolean getArchived() {
        return archived;
    }
    
    public void setArchived(Boolean archived) {
        this.archived = archived;
    }
    
    public boolean hasTitle() {
        return title != null;
    }
    
    public boolean hasDescription() {
        return description != null;
    }
    
    public boolean hasContent() {
        return content != null;
    }
    
    public boolean hasTagIds() {
        return tagIds != null;
    }
    
    public boolean hasArchived() {
        return archived != null;
    }
}