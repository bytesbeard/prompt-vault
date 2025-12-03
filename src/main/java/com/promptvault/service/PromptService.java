package com.promptvault.service;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.entity.Tag;
import com.promptvault.exception.ResourceNotFoundException;
import com.promptvault.repository.PromptRepository;
import com.promptvault.repository.PromptVersionRepository;
import com.promptvault.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class PromptService {

    private final PromptRepository promptRepository;
    private final PromptVersionRepository versionRepository;
    private final TagRepository tagRepository;
    private final DiffService diffService;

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

    public Page<Prompt> findAll(Pageable pageable) {
        return promptRepository.findAll(pageable);
    }

    public Optional<Prompt> findById(Long id) {
        return promptRepository.findById(id);
    }

    public Prompt getById(Long id) {
        return promptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt", "id", id));
    }

    public List<Prompt> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return promptRepository.fuzzySearch(query.trim().toLowerCase());
    }

    public List<Prompt> findByTag(String tagName) {
        return promptRepository.findByTagName(tagName);
    }

    public List<Prompt> findByCategory(String category) {
        return promptRepository.findByCategoryOrderByUpdatedAtDesc(category);
    }

    public Prompt create(Prompt prompt, Set<String> tagNames) {
        prompt.setCreatedAt(LocalDateTime.now());
        prompt.setUpdatedAt(LocalDateTime.now());
        prompt.setCurrentVersion(1);

        Set<Tag> tags = resolveOrCreateTags(tagNames);
        prompt.setTags(tags);

        Prompt saved = promptRepository.save(prompt);

        // Create initial version
        PromptVersion version = new PromptVersion();
        version.setPrompt(saved);
        version.setVersionNumber(1);
        version.setContent(saved.getContent());
        version.setChangeNote("Initial version");
        version.setCreatedAt(LocalDateTime.now());
        versionRepository.save(version);

        return saved;
    }

    public Prompt update(Long id, Prompt updated, Set<String> tagNames, String changeNote) {
        Prompt existing = getById(id);

        boolean contentChanged = !existing.getContent().equals(updated.getContent());

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setUpdatedAt(LocalDateTime.now());

        // Clear existing tags and set new ones
        existing.getTags().clear();
        Set<Tag> tags = resolveOrCreateTags(tagNames);
        existing.setTags(tags);

        if (contentChanged) {
            existing.setContent(updated.getContent());
            existing.setCurrentVersion(existing.getCurrentVersion() + 1);

            PromptVersion version = new PromptVersion();
            version.setPrompt(existing);
            version.setVersionNumber(existing.getCurrentVersion());
            version.setContent(updated.getContent());
            version.setChangeNote(changeNote != null ? changeNote : "Updated content");
            version.setCreatedAt(LocalDateTime.now());
            versionRepository.save(version);
        }

        return promptRepository.save(existing);
    }

    public void delete(Long id) {
        Prompt prompt = getById(id);
        
        // Clear tag associations first to avoid constraint issues
        prompt.getTags().clear();
        promptRepository.save(prompt);
        
        // Delete all versions
        versionRepository.deleteByPromptId(id);
        
        // Now delete the prompt
        promptRepository.delete(prompt);
    }

    public List<PromptVersion> getVersionHistory(Long promptId) {
        Prompt prompt = getById(promptId);
        return versionRepository.findByPromptOrderByVersionNumberDesc(prompt);
    }

    public PromptVersion getVersion(Long promptId, Integer versionNumber) {
        Prompt prompt = getById(promptId);
        return versionRepository.findByPromptAndVersionNumber(prompt, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Version", "number", versionNumber));
    }

    public String getVersionDiff(Long promptId, Integer fromVersion, Integer toVersion) {
        PromptVersion from = getVersion(promptId, fromVersion);
        PromptVersion to = getVersion(promptId, toVersion);
        return diffService.generateDiff(from.getContent(), to.getContent());
    }

    public Prompt rollback(Long promptId, Integer targetVersion) {
        Prompt prompt = getById(promptId);
        PromptVersion version = getVersion(promptId, targetVersion);

        prompt.setContent(version.getContent());
        prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
        prompt.setUpdatedAt(LocalDateTime.now());

        PromptVersion newVersion = new PromptVersion();
        newVersion.setPrompt(prompt);
        newVersion.setVersionNumber(prompt.getCurrentVersion());
        newVersion.setContent(version.getContent());
        newVersion.setChangeNote("Rolled back to version " + targetVersion);
        newVersion.setCreatedAt(LocalDateTime.now());
        versionRepository.save(newVersion);

        return promptRepository.save(prompt);
    }

    public List<String> getAllCategories() {
        return promptRepository.findDistinctCategories();
    }

    private Set<Tag> resolveOrCreateTags(Set<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new HashSet<>();
        }

        return tagNames.stream()
                .filter(name -> name != null && !name.trim().isEmpty())
                .map(name -> {
                    String normalized = name.trim().toLowerCase();
                    return tagRepository.findByName(normalized)
                            .orElseGet(() -> {
                                Tag newTag = new Tag();
                                newTag.setName(normalized);
                                newTag.setCreatedAt(LocalDateTime.now());
                                return tagRepository.save(newTag);
                            });
                })
                .collect(Collectors.toSet());
    }
}
