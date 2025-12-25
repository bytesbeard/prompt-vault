package com.promptvault.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateTagRequest {
    
    @Size(min = 1, max = 50, message = "Tag name must be between 1 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9-_]+$", message = "Tag name can only contain letters, numbers, hyphens, and underscores")
    private String name;
    
    @Size(max = 7, message = "Color must be a valid hex color code")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be a valid hex color code (e.g., #FF5733)")
    private String color;
    
    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;
    
    private Long parentId;
    
    public UpdateTagRequest() {}
    
    public UpdateTagRequest(String name, String color, String description, Long parentId) {
        this.name = name;
        this.color = color;
        this.description = description;
        this.parentId = parentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Long getParentId() {
        return parentId;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
    
    public boolean hasName() {
        return name != null;
    }
    
    public boolean hasColor() {
        return color != null;
    }
    
    public boolean hasDescription() {
        return description != null;
    }
    
    public boolean hasParentId() {
        return parentId != null;
    }
}