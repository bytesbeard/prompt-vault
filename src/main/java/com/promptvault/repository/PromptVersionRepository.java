package com.promptvault.repository;

import com.promptvault.entity.Prompt;
import com.promptvault.entity.PromptVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromptVersionRepository extends JpaRepository<PromptVersion, Long> {

    List<PromptVersion> findByPromptOrderByVersionNumberDesc(Prompt prompt);

    Optional<PromptVersion> findByPromptAndVersionNumber(Prompt prompt, Integer versionNumber);

    @Query("SELECT pv FROM PromptVersion pv WHERE pv.prompt.id = :promptId ORDER BY pv.versionNumber DESC")
    List<PromptVersion> findByPromptIdOrderByVersionNumberDesc(@Param("promptId") Long promptId);

    @Query("SELECT MAX(pv.versionNumber) FROM PromptVersion pv WHERE pv.prompt = :prompt")
    Optional<Integer> findMaxVersionNumber(@Param("prompt") Prompt prompt);

    long countByPrompt(Prompt prompt);

    @Modifying
    @Query("DELETE FROM PromptVersion pv WHERE pv.prompt.id = :promptId")
    void deleteByPromptId(@Param("promptId") Long promptId);
}
