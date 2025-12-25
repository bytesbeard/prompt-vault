package com.promptvault.dto;

import com.promptvault.entity.PromptVersion;

import java.time.LocalDateTime;

public class VersionDto {
    
    private Long id;
    private Integer versionNumber;
    private String content;
    private String changeDescription;
    private LocalDateTime createdAt;
    private Long promptId;
    private String promptTitle;
    
    public VersionDto() {}
    
    public VersionDto(Long id, Integer versionNumber, String content, String changeDescription, 
                      LocalDateTime createdAt, Long promptId, String promptTitle) {
        this.id = id;
        this.versionNumber = versionNumber;
        this.content = content;
        this.changeDescription = changeDescription;
        this.createdAt = createdAt;
        this.promptId = promptId;
        this.promptTitle = promptTitle;
    }
    
    public static VersionDto fromEntity(PromptVersion version) {
        VersionDto dto = new VersionDto();
        dto.setId(version.getId());
        dto.setVersionNumber(version.getVersionNumber());
        dto.setContent(version.getContent());
        dto.setChangeDescription(version.getChangeDescription());
        dto.setCreatedAt(version.getCreatedAt());
        if (version.getPrompt() != null) {
            dto.setPromptId(version.getPrompt().getId());
            dto.setPromptTitle(version.getPrompt().getTitle());
        }
        return dto;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getVersionNumber() {
        return versionNumber;
    }
    
    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getChangeDescription() {
        return changeDescription;
    }
    
    public void setChangeDescription(String changeDescription) {
        this.changeDescription = changeDescription;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Long getPromptId() {
        return promptId;
    }
    
    public void setPromptId(Long promptId) {
        this.promptId = promptId;
    }
    
    public String getPromptTitle() {
        return promptTitle;
    }
    
    public void setPromptTitle(String promptTitle) {
        this.promptTitle = promptTitle;
    }
    
    public String getFormattedDate() {
        if (createdAt == null) return "";
        return createdAt.toLocalDate().toString();
    }
}