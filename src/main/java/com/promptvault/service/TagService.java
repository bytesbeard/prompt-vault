package com.promptvault.service;

import com.promptvault.entity.Tag;
import com.promptvault.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> findAll() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    public List<Tag> findRootTags() {
        return tagRepository.findByParentIsNullOrderByNameAsc();
    }

    public Optional<Tag> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return tagRepository.findById(id);
    }

    public Optional<Tag> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        return tagRepository.findByNameIgnoreCase(name.trim());
    }

    public Tag create(String name, String color, Long parentId) {
        validateTagInput(name);

        String normalizedName = name.trim();
        if (tagRepository.findByNameIgnoreCase(normalizedName).isPresent()) {
            throw new IllegalArgumentException("Tag with name '" + normalizedName + "' already exists");
        }

        Tag tag = new Tag();
        tag.setName(normalizedName);
        tag.setColor(normalizeColor(color));
        tag.setCreatedAt(LocalDateTime.now());

        if (parentId != null) {
            Tag parent = tagRepository.findById(parentId)
                    .orElseThrow(() -> new NoSuchElementException("Parent tag not found with id: " + parentId));
            
            // Prevent circular hierarchy
            if (wouldCreateCycle(tag, parent)) {
                throw new IllegalArgumentException("Setting this parent would create a circular hierarchy");
            }
            tag.setParent(parent);
        }

        return tagRepository.save(tag);
    }

    public Tag update(Long id, String name, String color, Long parentId) {
        if (id == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        validateTagInput(name);

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tag not found with id: " + id));

        String normalizedName = name.trim();
        Optional<Tag> existingTag = tagRepository.findByNameIgnoreCase(normalizedName);
        if (existingTag.isPresent() && !existingTag.get().getId().equals(id)) {
            throw new IllegalArgumentException("Tag with name '" + normalizedName + "' already exists");
        }

        tag.setName(normalizedName);
        tag.setColor(normalizeColor(color));

        if (parentId != null) {
            if (parentId.equals(id)) {
                throw new IllegalArgumentException("A tag cannot be its own parent");
            }
            Tag parent = tagRepository.findById(parentId)
                    .orElseThrow(() -> new NoSuchElementException("Parent tag not found with id: " + parentId));
            
            if (wouldCreateCycle(tag, parent)) {
                throw new IllegalArgumentException("Setting this parent would create a circular hierarchy");
            }
            tag.setParent(parent);
        } else {
            tag.setParent(null);
        }

        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Tag ID cannot be null");
        }
        
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tag not found with id: " + id));

        // Move children to parent (or make them root tags)
        List<Tag> children = tagRepository.findByParentOrderByNameAsc(tag);
        for (Tag child : children) {
            child.setParent(tag.getParent());
            tagRepository.save(child);
        }

        tagRepository.delete(tag);
    }

    public List<Tag> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return tagRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query.trim());
    }

    public List<Tag> getChildren(Long parentId) {
        if (parentId == null) {
            return findRootTags();
        }
        Tag parent = tagRepository.findById(parentId)
                .orElseThrow(() -> new NoSuchElementException("Tag not found with id: " + parentId));
        return tagRepository.findByParentOrderByNameAsc(parent);
    }

    public List<Tag> getAncestors(Long tagId) {
        if (tagId == null) {
            return Collections.emptyList();
        }
        
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag == null) {
            return Collections.emptyList();
        }

        List<Tag> ancestors = new ArrayList<>();
        Tag current = tag.getParent();
        Set<Long> visited = new HashSet<>();

        while (current != null && !visited.contains(current.getId())) {
            visited.add(current.getId());
            ancestors.add(current);
            current = current.getParent();
        }

        Collections.reverse(ancestors);
        return ancestors;
    }

    public List<Tag> getDescendants(Long tagId) {
        if (tagId == null) {
            return Collections.emptyList();
        }

        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag == null) {
            return Collections.emptyList();
        }

        List<Tag> descendants = new ArrayList<>();
        collectDescendants(tag, descendants, new HashSet<>());
        return descendants;
    }

    public Map<Tag, List<Tag>> getTagHierarchy() {
        List<Tag> rootTags = findRootTags();
        Map<Tag, List<Tag>> hierarchy = new LinkedHashMap<>();

        for (Tag root : rootTags) {
            hierarchy.put(root, getDescendants(root.getId()));
        }

        return hierarchy;
    }

    private void collectDescendants(Tag tag, List<Tag> descendants, Set<Long> visited) {
        if (visited.contains(tag.getId())) {
            return; // Prevent infinite loops
        }
        visited.add(tag.getId());

        List<Tag> children = tagRepository.findByParentOrderByNameAsc(tag);
        for (Tag child : children) {
            descendants.add(child);
            collectDescendants(child, descendants, visited);
        }
    }

    private boolean wouldCreateCycle(Tag tag, Tag newParent) {
        if (tag.getId() == null) {
            return false; // New tag, can't create cycle
        }
        
        Tag current = newParent;
        Set<Long> visited = new HashSet<>();
        
        while (current != null) {
            if (visited.contains(current.getId())) {
                return true; // Already in a cycle
            }
            if (current.getId().equals(tag.getId())) {
                return true; // Would create cycle
            }
            visited.add(current.getId());
            current = current.getParent();
        }
        
        return false;
    }

    private void validateTagInput(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be null or empty");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Tag name cannot exceed 100 characters");
        }
    }

    private String normalizeColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            return "#6B7280"; // Default gray color
        }
        String normalized = color.trim();
        if (!normalized.startsWith("#")) {
            normalized = "#" + normalized;
        }
        if (!normalized.matches("^#[0-9A-Fa-f]{6}$")) {
            return "#6B7280"; // Invalid color, return default
        }
        return normalized.toUpperCase();
    }
}