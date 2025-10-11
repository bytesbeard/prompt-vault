package com.promptvault.repository;

import com.promptvault.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    
    Optional<Tag> findByName(String name);
    
    Optional<Tag> findBySlug(String slug);
    
    boolean existsByName(String name);
    
    boolean existsBySlug(String slug);
    
    List<Tag> findByParentIsNull();
    
    List<Tag> findByParentId(Long parentId);
    
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Tag> searchByName(@Param("query") String query);
    
    @Query("SELECT t FROM Tag t LEFT JOIN FETCH t.children WHERE t.parent IS NULL ORDER BY t.name")
    List<Tag> findAllRootTagsWithChildren();
    
    @Query("SELECT DISTINCT t FROM Tag t JOIN t.prompts p WHERE p.id = :promptId")
    List<Tag> findByPromptId(@Param("promptId") Long promptId);
    
    @Query("SELECT t FROM Tag t WHERE t.color IS NOT NULL ORDER BY t.name")
    List<Tag> findAllWithColor();
}
