package com.promptvault.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VariableSubstitutionService {
    
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\}\\}");
    private static final Pattern VARIABLE_WITH_DEFAULT_PATTERN = Pattern.compile("\\{\\{\\s*([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\|\\s*([^}]*)\\s*\\}\\}");
    
    /**
     * Extract all variable names from a prompt template.
     * Variables are in the format {{variable_name}} or {{variable_name|default_value}}
     */
    public Set<String> extractVariables(String template) {
        Set<String> variables = new LinkedHashSet<>();
        
        if (template == null || template.isEmpty()) {
            return variables;
        }
        
        // First check for variables with defaults
        Matcher defaultMatcher = VARIABLE_WITH_DEFAULT_PATTERN.matcher(template);
        while (defaultMatcher.find()) {
            variables.add(defaultMatcher.group(1));
        }
        
        // Then check for simple variables
        Matcher simpleMatcher = VARIABLE_PATTERN.matcher(template);
        while (simpleMatcher.find()) {
            variables.add(simpleMatcher.group(1));
        }
        
        return variables;
    }
    
    /**
     * Extract variables with their default values (if any).
     */
    public Map<String, String> extractVariablesWithDefaults(String template) {
        Map<String, String> variables = new LinkedHashMap<>();
        
        if (template == null || template.isEmpty()) {
            return variables;
        }
        
        // First extract variables with defaults
        Matcher defaultMatcher = VARIABLE_WITH_DEFAULT_PATTERN.matcher(template);
        while (defaultMatcher.find()) {
            variables.put(defaultMatcher.group(1), defaultMatcher.group(2).trim());
        }
        
        // Then extract simple variables (with null as default)
        Matcher simpleMatcher = VARIABLE_PATTERN.matcher(template);
        while (simpleMatcher.find()) {
            String varName = simpleMatcher.group(1);
            if (!variables.containsKey(varName)) {
                variables.put(varName, null);
            }
        }
        
        return variables;
    }
    
    /**
     * Substitute variables in a template with provided values.
     * If a variable has a default and no value is provided, the default is used.
     * If no value or default is available, the placeholder remains unchanged.
     */
    public String substitute(String template, Map<String, String> values) {
        if (template == null || template.isEmpty()) {
            return template;
        }
        
        if (values == null) {
            values = Collections.emptyMap();
        }
        
        String result = template;
        
        // First handle variables with defaults
        Matcher defaultMatcher = VARIABLE_WITH_DEFAULT_PATTERN.matcher(result);
        StringBuffer sb = new StringBuffer();
        while (defaultMatcher.find()) {
            String varName = defaultMatcher.group(1);
            String defaultValue = defaultMatcher.group(2).trim();
            String replacement = values.getOrDefault(varName, defaultValue);
            defaultMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        defaultMatcher.appendTail(sb);
        result = sb.toString();
        
        // Then handle simple variables
        Matcher simpleMatcher = VARIABLE_PATTERN.matcher(result);
        sb = new StringBuffer();
        while (simpleMatcher.find()) {
            String varName = simpleMatcher.group(1);
            if (values.containsKey(varName)) {
                simpleMatcher.appendReplacement(sb, Matcher.quoteReplacement(values.get(varName)));
            } else {
                // Keep the original placeholder if no value provided
                simpleMatcher.appendReplacement(sb, Matcher.quoteReplacement(simpleMatcher.group(0)));
            }
        }
        simpleMatcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * Validate that all required variables (without defaults) have values provided.
     */
    public List<String> getMissingVariables(String template, Map<String, String> values) {
        List<String> missing = new ArrayList<>();
        Map<String, String> varsWithDefaults = extractVariablesWithDefaults(template);
        
        for (Map.Entry<String, String> entry : varsWithDefaults.entrySet()) {
            String varName = entry.getKey();
            String defaultValue = entry.getValue();
            
            // Variable is missing if it has no default and no value provided
            if (defaultValue == null && (values == null || !values.containsKey(varName))) {
                missing.add(varName);
            }
        }
        
        return missing;
    }
    
    /**
     * Check if a template contains any variables.
     */
    public boolean hasVariables(String template) {
        if (template == null || template.isEmpty()) {
            return false;
        }
        return VARIABLE_PATTERN.matcher(template).find() || 
               VARIABLE_WITH_DEFAULT_PATTERN.matcher(template).find();
    }
    
    /**
     * Preview substitution by replacing variables with example values.
     */
    public String preview(String template) {
        Map<String, String> varsWithDefaults = extractVariablesWithDefaults(template);
        Map<String, String> previewValues = new HashMap<>();
        
        for (Map.Entry<String, String> entry : varsWithDefaults.entrySet()) {
            String varName = entry.getKey();
            String defaultValue = entry.getValue();
            previewValues.put(varName, defaultValue != null ? defaultValue : "[" + varName + "]");
        }
        
        return substitute(template, previewValues);
    }
}
