package com.promptvault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main entry point for the Prompt Vault application.
 * 
 * Prompt Vault is a self-hosted prompt management system for organizing
 * and versioning AI chat prompts with instant HTMX-powered search.
 * 
 * Features:
 * - Tag-based prompt organization with hierarchical categories
 * - Fuzzy search powered by HTMX for instant filtering
 * - Prompt versioning with diff viewing and rollback
 * - Quick-copy with variable placeholder substitution
 * - REST API for programmatic access
 * - Docker-compose setup with SQLite persistence
 */
@SpringBootApplication
@EnableJpaAuditing
public class PromptVaultApplication {

    public static void main(String[] args) {
        SpringApplication.run(PromptVaultApplication.class, args);
    }
}
