package com.promptvault.repository;

import com.promptvault.entity.Prompt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromptRepository extends JpaRepository<Prompt, Long> {
    
    Optional<Prompt> findBySlug(String slug);
    
    boolean existsBySlug(String slug);
    
    List<Prompt> findByIsActiveTrue();
    
    Page<Prompt> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT p FROM Prompt p WHERE p.isActive = true AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Prompt> searchByQuery(@Param("query") String query);
    
    @Query("SELECT p FROM Prompt p WHERE p.isActive = true AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Prompt> searchByQuery(@Param("query") String query, Pageable pageable);
    
    @Query("SELECT DISTINCT p FROM Prompt p JOIN p.tags t WHERE t.id IN :tagIds AND p.isActive = true")
    List<Prompt> findByTagIds(@Param("tagIds") List<Long> tagIds);
    
    @Query("SELECT DISTINCT p FROM Prompt p JOIN p.tags t WHERE t.id IN :tagIds AND p.isActive = true")
    Page<Prompt> findByTagIds(@Param("tagIds") List<Long> tagIds, Pageable pageable);
    
    @Query("SELECT DISTINCT p FROM Prompt p JOIN p.tags t " +
           "WHERE t.id IN :tagIds AND p.isActive = true AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Prompt> searchByQueryAndTagIds(@Param("query") String query, @Param("tagIds") List<Long> tagIds);
    
    @Query("SELECT p FROM Prompt p WHERE p.isActive = true ORDER BY p.usageCount DESC")
    List<Prompt> findMostUsed(Pageable pageable);
    
    @Query("SELECT p FROM Prompt p WHERE p.isActive = true ORDER BY p.updatedAt DESC")
    List<Prompt> findRecentlyUpdated(Pageable pageable);
    
    @Query("SELECT COUNT(p) FROM Prompt p WHERE p.isActive = true")
    long countActive();
}
