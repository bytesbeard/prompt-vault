package com.promptvault.service;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.entity.Tag;
import com.promptvault.repository.PromptRepository;
import com.promptvault.repository.PromptVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class PromptService {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");

    private final PromptRepository promptRepository;
    private final PromptVersionRepository promptVersionRepository;
    private final TagService tagService;

    public PromptService(PromptRepository promptRepository,
                         PromptVersionRepository promptVersionRepository,
                         TagService tagService) {
        this.promptRepository = promptRepository;
        this.promptVersionRepository = promptVersionRepository;
        this.tagService = tagService;
    }

    public List<Prompt> findAll() {
        return promptRepository.findAllByOrderByUpdatedAtDesc();
    }

    public Optional<Prompt> findById(Long id) {
        return promptRepository.findById(id);
    }

    public List<Prompt> searchByTitle(String query) {
        return promptRepository.findByTitleContainingIgnoreCaseOrderByUpdatedAtDesc(query);
    }

    public List<Prompt> findByTag(Tag tag) {
        return promptRepository.findByTagsContainingOrderByUpdatedAtDesc(tag);
    }

    public List<Prompt> searchFuzzy(String query) {
        return promptRepository.searchByTitleOrContent(query);
    }

    public Prompt create(String title, String content, String description, Set<Tag> tags) {
        Prompt prompt = new Prompt();
        prompt.setTitle(title);
        prompt.setContent(content);
        prompt.setDescription(description);
        prompt.setTags(tags);
        prompt.setCurrentVersion(1);

        Prompt savedPrompt = promptRepository.save(prompt);

        // Create initial version
        createVersion(savedPrompt, content, "Initial version");

        return savedPrompt;
    }

    public Prompt update(Long id, String title, String content, String description, 
                         Set<Tag> tags, String changeNote) {
        Prompt prompt = promptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + id));

        boolean contentChanged = !prompt.getContent().equals(content);

        prompt.setTitle(title);
        prompt.setContent(content);
        prompt.setDescription(description);
        prompt.setTags(tags);
        prompt.setUpdatedAt(LocalDateTime.now());

        if (contentChanged) {
            prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
            createVersion(prompt, content, changeNote);
        }

        return promptRepository.save(prompt);
    }

    public void delete(Long id) {
        Prompt prompt = promptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + id));
        promptRepository.delete(prompt);
    }

    public List<PromptVersion> getVersionHistory(Long promptId) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + promptId));
        return promptVersionRepository.findByPromptOrderByVersionNumberDesc(prompt);
    }

    public Optional<PromptVersion> getVersion(Long promptId, Integer versionNumber) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + promptId));
        return promptVersionRepository.findByPromptAndVersionNumber(prompt, versionNumber);
    }

    public Prompt rollbackToVersion(Long promptId, Integer versionNumber) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + promptId));

        PromptVersion version = promptVersionRepository.findByPromptAndVersionNumber(prompt, versionNumber)
                .orElseThrow(() -> new IllegalArgumentException("Version not found: " + versionNumber));

        prompt.setContent(version.getContent());
        prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
        prompt.setUpdatedAt(LocalDateTime.now());

        createVersion(prompt, version.getContent(), "Rollback to version " + versionNumber);

        return promptRepository.save(prompt);
    }

    public String substituteVariables(String content, java.util.Map<String, String> variables) {
        if (variables == null || variables.isEmpty()) {
            return content;
        }

        String result = content;
        for (java.util.Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            result = result.replace(placeholder, entry.getValue());
        }
        return result;
    }

    public List<String> extractVariables(String content) {
        List<String> variables = new java.util.ArrayList<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(content);
        while (matcher.find()) {
            String variable = matcher.group(1).trim();
            if (!variables.contains(variable)) {
                variables.add(variable);
            }
        }
        return variables;
    }

    public void incrementCopyCount(Long promptId) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found with id: " + promptId));
        prompt.setCopyCount(prompt.getCopyCount() + 1);
        promptRepository.save(prompt);
    }

    public List<Prompt> findMostCopied(int limit) {
        return promptRepository.findTopByOrderByCopyCountDesc(limit);
    }

    private void createVersion(Prompt prompt, String content, String changeNote) {
        PromptVersion version = new PromptVersion();
        version.setPrompt(prompt);
        version.setVersionNumber(prompt.getCurrentVersion());
        version.setContent(content);
        version.setChangeNote(changeNote);
        promptVersionRepository.save(version);
    }
}
