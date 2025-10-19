package com.promptvault.service;

import com.promptvault.entity.Tag;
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

    public Optional<Tag> findById(Long id) {
        return tagRepository.findById(id);
    }

    public Optional<Tag> findByName(String name) {
        return tagRepository.findByName(name);
    }

    public List<Tag> findRootTags() {
        return tagRepository.findByParentIsNullOrderByNameAsc();
    }

    public List<Tag> findByParent(Tag parent) {
        return tagRepository.findByParentOrderByNameAsc(parent);
    }

    public List<Tag> searchByName(String query) {
        return tagRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query);
    }

    public Tag create(String name, String color, Tag parent) {
        if (tagRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Tag with name '" + name + "' already exists");
        }

        Tag tag = new Tag();
        tag.setName(name);
        tag.setColor(color != null ? color : "#6366f1");
        tag.setParent(parent);

        return tagRepository.save(tag);
    }

    public Tag update(Long id, String name, String color, Tag parent) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + id));

        Optional<Tag> existingWithName = tagRepository.findByName(name);
        if (existingWithName.isPresent() && !existingWithName.get().getId().equals(id)) {
            throw new IllegalArgumentException("Tag with name '" + name + "' already exists");
        }

        // Prevent circular parent reference
        if (parent != null && isDescendant(tag, parent)) {
            throw new IllegalArgumentException("Cannot set a descendant as parent");
        }

        tag.setName(name);
        if (color != null) {
            tag.setColor(color);
        }
        tag.setParent(parent);

        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + id));

        // Move children to parent before deleting
        List<Tag> children = tagRepository.findByParentOrderByNameAsc(tag);
        for (Tag child : children) {
            child.setParent(tag.getParent());
            tagRepository.save(child);
        }

        tagRepository.delete(tag);
    }

    public Tag getOrCreate(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> create(name, null, null));
    }

    private boolean isDescendant(Tag ancestor, Tag potentialDescendant) {
        if (potentialDescendant == null) {
            return false;
        }
        if (potentialDescendant.getId().equals(ancestor.getId())) {
            return true;
        }
        return isDescendant(ancestor, potentialDescendant.getParent());
    }
}
