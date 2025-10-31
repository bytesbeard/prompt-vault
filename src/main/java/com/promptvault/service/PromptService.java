package com.promptvault.service;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import com.promptvault.entity.Tag;
import com.promptvault.repository.PromptRepository;
import com.promptvault.repository.PromptVersionRepository;
import com.promptvault.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class PromptService {

    private final PromptRepository promptRepository;
    private final PromptVersionRepository versionRepository;
    private final TagRepository tagRepository;
    private final DiffService diffService;

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");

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
        if (id == null) {
            return Optional.empty();
        }
        return promptRepository.findById(id);
    }

    public Prompt create(String title, String content, String description, Set<Long> tagIds) {
        validatePromptInput(title, content);

        Prompt prompt = new Prompt();
        prompt.setTitle(title.trim());
        prompt.setContent(content);
        prompt.setDescription(description != null ? description.trim() : null);
        prompt.setCurrentVersion(1);
        prompt.setCreatedAt(LocalDateTime.now());
        prompt.setUpdatedAt(LocalDateTime.now());

        if (tagIds != null && !tagIds.isEmpty()) {
            Set<Tag> tags = tagIds.stream()
                    .filter(Objects::nonNull)
                    .map(tagRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());
            prompt.setTags(tags);
        } else {
            prompt.setTags(new HashSet<>());
        }

        Prompt saved = promptRepository.save(prompt);
        createVersion(saved, content, "Initial version");

        return saved;
    }

    public Prompt update(Long id, String title, String content, String description, Set<Long> tagIds) {
        if (id == null) {
            throw new IllegalArgumentException("Prompt ID cannot be null");
        }
        validatePromptInput(title, content);

        Prompt prompt = promptRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Prompt not found with id: " + id));

        boolean contentChanged = !content.equals(prompt.getContent());

        prompt.setTitle(title.trim());
        prompt.setContent(content);
        prompt.setDescription(description != null ? description.trim() : null);
        prompt.setUpdatedAt(LocalDateTime.now());

        if (tagIds != null) {
            Set<Tag> tags = tagIds.stream()
                    .filter(Objects::nonNull)
                    .map(tagRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());
            prompt.setTags(tags);
        }

        if (contentChanged) {
            prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
            createVersion(prompt, content, null);
        }

        return promptRepository.save(prompt);
    }

    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Prompt ID cannot be null");
        }
        if (!promptRepository.existsById(id)) {
            throw new NoSuchElementException("Prompt not found with id: " + id);
        }
        promptRepository.deleteById(id);
    }

    public List<Prompt> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return promptRepository.searchByTitleOrContent(query.trim());
    }

    public List<Prompt> findByTag(Long tagId) {
        if (tagId == null) {
            return Collections.emptyList();
        }
        return promptRepository.findByTagId(tagId);
    }

    public List<Prompt> findByTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return findAll();
        }
        Set<Long> validTagIds = tagIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (validTagIds.isEmpty()) {
            return findAll();
        }
        return promptRepository.findByTagIds(validTagIds, validTagIds.size());
    }

    public List<PromptVersion> getVersionHistory(Long promptId) {
        if (promptId == null) {
            return Collections.emptyList();
        }
        return versionRepository.findByPromptIdOrderByVersionNumberDesc(promptId);
    }

    public Optional<PromptVersion> getVersion(Long promptId, Integer versionNumber) {
        if (promptId == null || versionNumber == null) {
            return Optional.empty();
        }
        return versionRepository.findByPromptIdAndVersionNumber(promptId, versionNumber);
    }

    public Prompt rollbackToVersion(Long promptId, Integer versionNumber) {
        if (promptId == null || versionNumber == null) {
            throw new IllegalArgumentException("Prompt ID and version number cannot be null");
        }

        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new NoSuchElementException("Prompt not found with id: " + promptId));

        PromptVersion version = versionRepository.findByPromptIdAndVersionNumber(promptId, versionNumber)
                .orElseThrow(() -> new NoSuchElementException("Version " + versionNumber + " not found for prompt: " + promptId));

        prompt.setContent(version.getContent());
        prompt.setCurrentVersion(prompt.getCurrentVersion() + 1);
        prompt.setUpdatedAt(LocalDateTime.now());

        createVersion(prompt, version.getContent(), "Rollback to version " + versionNumber);

        return promptRepository.save(prompt);
    }

    public String getVersionDiff(Long promptId, Integer fromVersion, Integer toVersion) {
        if (promptId == null || fromVersion == null || toVersion == null) {
            throw new IllegalArgumentException("Prompt ID and version numbers cannot be null");
        }

        PromptVersion from = versionRepository.findByPromptIdAndVersionNumber(promptId, fromVersion)
                .orElseThrow(() -> new NoSuchElementException("Version " + fromVersion + " not found"));

        PromptVersion to = versionRepository.findByPromptIdAndVersionNumber(promptId, toVersion)
                .orElseThrow(() -> new NoSuchElementException("Version " + toVersion + " not found"));

        return diffService.generateDiff(from.getContent(), to.getContent());
    }

    public String substituteVariables(Long promptId, Map<String, String> variables) {
        if (promptId == null) {
            throw new IllegalArgumentException("Prompt ID cannot be null");
        }

        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new NoSuchElementException("Prompt not found with id: " + promptId));

        return substituteVariables(prompt.getContent(), variables);
    }

    public String substituteVariables(String content, Map<String, String> variables) {
        if (content == null) {
            return "";
        }
        if (variables == null || variables.isEmpty()) {
            return content;
        }

        String result = content;
        Matcher matcher = VARIABLE_PATTERN.matcher(content);

        while (matcher.find()) {
            String variableName = matcher.group(1).trim();
            String value = variables.get(variableName);
            if (value != null) {
                result = result.replace("{{" + matcher.group(1) + "}}", value);
            }
        }

        return result;
    }

    public Set<String> extractVariables(Long promptId) {
        if (promptId == null) {
            return Collections.emptySet();
        }

        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new NoSuchElementException("Prompt not found with id: " + promptId));

        return extractVariables(prompt.getContent());
    }

    public Set<String> extractVariables(String content) {
        if (content == null || content.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> variables = new LinkedHashSet<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(content);

        while (matcher.find()) {
            variables.add(matcher.group(1).trim());
        }

        return variables;
    }

    private void createVersion(Prompt prompt, String content, String changeNote) {
        PromptVersion version = new PromptVersion();
        version.setPrompt(prompt);
        version.setVersionNumber(prompt.getCurrentVersion());
        version.setContent(content);
        version.setChangeNote(changeNote);
        version.setCreatedAt(LocalDateTime.now());

        versionRepository.save(version);
    }

    private void validatePromptInput(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("Content cannot be null or empty");
        }
        if (title.length() > 255) {
            throw new IllegalArgumentException("Title cannot exceed 255 characters");
        }
    }
}