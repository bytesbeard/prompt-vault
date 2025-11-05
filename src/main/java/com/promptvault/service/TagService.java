package com.promptvault.service;

import com.promptvault.entity.Tag;
import com.promptvault.exception.DuplicateResourceException;
import com.promptvault.exception.ResourceNotFoundException;
import com.promptvault.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
    }

    public Optional<Tag> findByName(String name) {
        return tagRepository.findByNameIgnoreCase(name);
    }

    public Tag create(Tag tag) {
        // Check for duplicate name
        if (tagRepository.findByNameIgnoreCase(tag.getName()).isPresent()) {
            throw new DuplicateResourceException("Tag", "name", tag.getName());
        }
        
        // Validate parent if set
        if (tag.getParent() != null && tag.getParent().getId() != null) {
            Tag parent = findById(tag.getParent().getId());
            tag.setParent(parent);
        }
        
        return tagRepository.save(tag);
    }

    public Tag update(Long id, Tag tagDetails) {
        Tag tag = findById(id);
        
        // Check for duplicate name (excluding current tag)
        tagRepository.findByNameIgnoreCase(tagDetails.getName())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Tag", "name", tagDetails.getName());
                });
        
        tag.setName(tagDetails.getName());
        tag.setColor(tagDetails.getColor());
        tag.setDescription(tagDetails.getDescription());
        
        // Update parent if changed
        if (tagDetails.getParent() != null && tagDetails.getParent().getId() != null) {
            // Prevent circular reference
            if (tagDetails.getParent().getId().equals(id)) {
                throw new IllegalArgumentException("Tag cannot be its own parent");
            }
            Tag parent = findById(tagDetails.getParent().getId());
            tag.setParent(parent);
        } else {
            tag.setParent(null);
        }
        
        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        Tag tag = findById(id);
        
        // Check if tag has children
        List<Tag> children = tagRepository.findByParentId(id);
        if (!children.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete tag with child tags. Delete or reassign children first.");
        }
        
        tagRepository.delete(tag);
    }

    public List<Tag> findRootTags() {
        return tagRepository.findByParentIsNullOrderByNameAsc();
    }

    public List<Tag> findByParentId(Long parentId) {
        return tagRepository.findByParentId(parentId);
    }

    public Tag findOrCreate(String name) {
        return tagRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.setName(name);
                    return tagRepository.save(newTag);
                });
    }
}