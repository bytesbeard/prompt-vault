package com.promptvault.service;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.entity.Tag;
import com.promptvault.exception.DuplicateResourceException;
import com.promptvault.exception.ResourceNotFoundException;
import com.promptvault.repository.PromptRepository;
import com.promptvault.repository.PromptVersionRepository;
import com.promptvault.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.ArrayList;

@Service
public class PromptService {

    private final PromptRepository promptRepository;
    private final PromptVersionRepository versionRepository;
    private final TagRepository tagRepository;
    private final DiffService diffService;

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*(\\w+)\\s*\\}\\}");

    @Autowired
    public PromptService(PromptRepository promptRepository,
                         PromptVersionRepository versionRepository,
                         TagRepository tagRepository,
                         DiffService diffService) {
        this.promptRepository = promptRepository;
        this.versionRepository = versionRepository;
        this.tagRepository = tagRepository;
        this.diffService = diffService;
    }

    public List<Prompt> findAll() {
        return promptRepository.findAllByOrderByUpdatedAtDesc();
    }

    public Optional<Prompt> findById(Long id) {
        return promptRepository.findById(id);
    }

    public Prompt getById(Long id) {
        return promptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt not found with id: " + id));
    }

    public List<Prompt> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return promptRepository.searchByTitleOrContent(query.trim());
    }

    public List<Prompt> findByTag(Long tagId) {
        return promptRepository.findByTagId(tagId);
    }

    public List<Prompt> searchWithTag(String query, Long tagId) {
        if (query == null || query.trim().isEmpty()) {
            return findByTag(tagId);
        }
        return promptRepository.searchByTitleOrContentAndTag(query.trim(), tagId);
    }

    @Transactional
    public Prompt create(String title, String content, String description, Set<Long> tagIds) {
        if (promptRepository.existsByTitle(title)) {
            throw new DuplicateResourceException("Prompt with title '" + title + "' already exists");
        }

        Prompt prompt = new Prompt();
        prompt.setTitle(title);
        prompt.setContent(content != null ? content : "");
        prompt.setDescription(description);
        prompt.setCurrentVersion(1);
        prompt.setCreatedAt(LocalDateTime.now());
        prompt.setUpdatedAt(LocalDateTime.now());

        if (tagIds != null && !tagIds.isEmpty()) {
            Set<Tag> tags = new HashSet<>(tagRepository.findAllById(tagIds));
            prompt.setTags(tags);
        }

        prompt = promptRepository.save(prompt);

        // Create initial version
        createVersion(prompt, prompt.getContent(), "Initial version");

        return prompt;
    }

    @Transactional
    public Prompt update(Long id, String title, String content, String description, 
                         Set<Long> tagIds, String changeNote) {
        Prompt prompt = getById(id);

        // Check for duplicate title (excluding current prompt)
        Optional<Prompt> existingWithTitle = promptRepository.findByTitle(title);
        if (existingWithTitle.isPresent() && !existingWithTitle.get().getId().equals(id)) {
            throw new DuplicateResourceException("Prompt with title '" + title + "' already exists");
        }

        // Check if content actually changed before creating new version
        String newContent = content != null ? content : "";
        String oldContent = prompt.getContent() != null ? prompt.getContent() : "";
        boolean contentChanged = !oldContent.equals(newContent);

        prompt.setTitle(title);
        prompt.setDescription(description);
        prompt.setUpdatedAt(LocalDateTime.now());

        if (tagIds != null) {
            Set<Tag> tags = new HashSet<>(tagRepository.findAllById(tagIds));
            prompt.setTags(tags);
        }

        // Only create new version if content changed
        if (contentChanged) {
            prompt.setContent(newContent);
            prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
            createVersion(prompt, newContent, changeNote != null ? changeNote : "Updated content");
        }

        return promptRepository.save(prompt);
    }

    @Transactional
    public void delete(Long id) {
        Prompt prompt = getById(id);
        // Versions will be cascade deleted
        promptRepository.delete(prompt);
    }

    private PromptVersion createVersion(Prompt prompt, String content, String changeNote) {
        PromptVersion version = new PromptVersion();
        version.setPrompt(prompt);
        version.setVersionNumber(prompt.getCurrentVersion());
        version.setContent(content != null ? content : "");
        version.setChangeNote(changeNote);
        version.setCreatedAt(LocalDateTime.now());
        return versionRepository.save(version);
    }

    public List<PromptVersion> getVersionHistory(Long promptId) {
        Prompt prompt = getById(promptId);
        return versionRepository.findByPromptOrderByVersionNumberDesc(prompt);
    }

    public PromptVersion getVersion(Long promptId, Integer versionNumber) {
        Prompt prompt = getById(promptId);
        return versionRepository.findByPromptAndVersionNumber(prompt, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Version " + versionNumber + " not found for prompt: " + promptId));
    }

    @Transactional
    public Prompt rollbackToVersion(Long promptId, Integer versionNumber) {
        Prompt prompt = getById(promptId);
        PromptVersion targetVersion = getVersion(promptId, versionNumber);

        // Don't rollback to current version
        if (prompt.getCurrentVersion().equals(versionNumber)) {
            return prompt;
        }

        String oldContent = prompt.getContent();
        String newContent = targetVersion.getContent() != null ? targetVersion.getContent() : "";
        
        // Check if rollback would actually change content
        if (oldContent != null && oldContent.equals(newContent)) {
            return prompt;
        }

        prompt.setContent(newContent);
        prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
        prompt.setUpdatedAt(LocalDateTime.now());

        createVersion(prompt, newContent, "Rolled back to version " + versionNumber);

        return promptRepository.save(prompt);
    }

    public List<DiffService.DiffLine> compareVersions(Long promptId, Integer fromVersion, Integer toVersion) {
        // Validate version numbers
        if (fromVersion != null && toVersion != null && fromVersion.equals(toVersion)) {
            return new ArrayList<>(); // No diff for same version
        }
        
        PromptVersion from = fromVersion != null ? getVersion(promptId, fromVersion) : null;
        PromptVersion to = toVersion != null ? getVersion(promptId, toVersion) : null;
        
        return diffService.generateDiff(from, to);
    }

    public String substituteVariables(String content, Map<String, String> variables) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        if (variables == null || variables.isEmpty()) {
            return content;
        }

        StringBuffer result = new StringBuffer();
        Matcher matcher = VARIABLE_PATTERN.matcher(content);

        while (matcher.find()) {
            String variableName = matcher.group(1);
            String replacement = variables.getOrDefault(variableName, matcher.group(0));
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    public List<String> extractVariables(String content) {
        List<String> variables = new ArrayList<>();
        
        if (content == null || content.isEmpty()) {
            return variables;
        }
        
        Matcher matcher = VARIABLE_PATTERN.matcher(content);
        while (matcher.find()) {
            String variable = matcher.group(1);
            if (!variables.contains(variable)) {
                variables.add(variable);
            }
        }
        return variables;
    }
}
