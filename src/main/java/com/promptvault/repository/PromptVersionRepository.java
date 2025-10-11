package com.promptvault.repository;

import com.promptvault.entity.PromptVersion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromptVersionRepository extends JpaRepository<PromptVersion, Long> {
    
    List<PromptVersion> findByPromptIdOrderByVersionNumberDesc(Long promptId);
    
    Page<PromptVersion> findByPromptIdOrderByVersionNumberDesc(Long promptId, Pageable pageable);
    
    Optional<PromptVersion> findByPromptIdAndVersionNumber(Long promptId, Integer versionNumber);
    
    @Query("SELECT pv FROM PromptVersion pv WHERE pv.prompt.id = :promptId ORDER BY pv.versionNumber DESC")
    List<PromptVersion> findLatestVersions(@Param("promptId") Long promptId, Pageable pageable);
    
    @Query("SELECT MAX(pv.versionNumber) FROM PromptVersion pv WHERE pv.prompt.id = :promptId")
    Optional<Integer> findMaxVersionNumber(@Param("promptId") Long promptId);
    
    @Query("SELECT pv FROM PromptVersion pv WHERE pv.prompt.id = :promptId AND pv.versionNumber = " +
           "(SELECT MAX(pv2.versionNumber) FROM PromptVersion pv2 WHERE pv2.prompt.id = :promptId)")
    Optional<PromptVersion> findLatestVersion(@Param("promptId") Long promptId);
    
    @Query("SELECT COUNT(pv) FROM PromptVersion pv WHERE pv.prompt.id = :promptId")
    long countByPromptId(@Param("promptId") Long promptId);
    
    void deleteByPromptId(Long promptId);
    
    @Query("SELECT pv FROM PromptVersion pv WHERE pv.changeMessage LIKE %:keyword%")
    List<PromptVersion> findByChangeMessageContaining(@Param("keyword") String keyword);
}
