package com.promptvault.service;

import com.promptvault.entity.Tag;
import com.promptvault.exception.DuplicateResourceException;
import com.promptvault.exception.ResourceNotFoundException;
import com.promptvault.repository.PromptRepository;
import com.promptvault.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TagService {

    private final TagRepository tagRepository;
    private final PromptRepository promptRepository;

    @Autowired
    public TagService(TagRepository tagRepository, PromptRepository promptRepository) {
        this.tagRepository = tagRepository;
        this.promptRepository = promptRepository;
    }

    public List<Tag> findAll() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    public Optional<Tag> findById(Long id) {
        return tagRepository.findById(id);
    }

    public Tag getById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
    }

    public Optional<Tag> findByName(String name) {
        return tagRepository.findByName(name.toLowerCase());
    }

    public List<Tag> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return tagRepository.searchByName(query.trim().toLowerCase());
    }

    public List<Tag> findByCategory(String category) {
        return tagRepository.findByCategoryOrderByNameAsc(category);
    }

    public Tag create(Tag tag) {
        String normalizedName = tag.getName().trim().toLowerCase();

        if (tagRepository.findByName(normalizedName).isPresent()) {
            throw new DuplicateResourceException("Tag", "name", normalizedName);
        }

        tag.setName(normalizedName);
        tag.setCreatedAt(LocalDateTime.now());

        return tagRepository.save(tag);
    }

    public Tag update(Long id, Tag updated) {
        Tag existing = getById(id);

        String normalizedName = updated.getName().trim().toLowerCase();

        // Check for duplicate name (excluding current tag)
        tagRepository.findByName(normalizedName)
                .filter(t -> !t.getId().equals(id))
                .ifPresent(t -> {
                    throw new DuplicateResourceException("Tag", "name", normalizedName);
                });

        existing.setName(normalizedName);
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setColor(updated.getColor());

        return tagRepository.save(existing);
    }

    public void delete(Long id) {
        Tag tag = getById(id);
        
        // Remove tag from all prompts that use it
        promptRepository.findByTagName(tag.getName()).forEach(prompt -> {
            prompt.getTags().removeIf(t -> t.getId().equals(id));
            promptRepository.save(prompt);
        });
        
        tagRepository.delete(tag);
    }

    public List<Tag> getPopularTags(int limit) {
        return tagRepository.findMostUsedTags(limit);
    }

    public List<String> getAllCategories() {
        return tagRepository.findDistinctCategories();
    }

    public long getPromptCount(Long tagId) {
        Tag tag = getById(tagId);
        return promptRepository.countByTagsContaining(tag);
    }
}
