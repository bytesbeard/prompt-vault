package com.promptvault.dto;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class SubstitutionResponse {
    
    private String original;
    private String substituted;
    private Set<String> variables;
    private Map<String, String> variablesWithDefaults;
    private List<String> missingVariables;
    private boolean hasVariables;
    
    public SubstitutionResponse() {
    }
    
    public String getOriginal() {
        return original;
    }
    
    public void setOriginal(String original) {
        this.original = original;
    }
    
    public String getSubstituted() {
        return substituted;
    }
    
    public void setSubstituted(String substituted) {
        this.substituted = substituted;
    }
    
    public Set<String> getVariables() {
        return variables;
    }
    
    public void setVariables(Set<String> variables) {
        this.variables = variables;
    }
    
    public Map<String, String> getVariablesWithDefaults() {
        return variablesWithDefaults;
    }
    
    public void setVariablesWithDefaults(Map<String, String> variablesWithDefaults) {
        this.variablesWithDefaults = variablesWithDefaults;
    }
    
    public List<String> getMissingVariables() {
        return missingVariables;
    }
    
    public void setMissingVariables(List<String> missingVariables) {
        this.missingVariables = missingVariables;
    }
    
    public boolean isHasVariables() {
        return hasVariables;
    }
    
    public void setHasVariables(boolean hasVariables) {
        this.hasVariables = hasVariables;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private final SubstitutionResponse response = new SubstitutionResponse();
        
        public Builder original(String original) {
            response.original = original;
            return this;
        }
        
        public Builder substituted(String substituted) {
            response.substituted = substituted;
            return this;
        }
        
        public Builder variables(Set<String> variables) {
            response.variables = variables;
            return this;
        }
        
        public Builder variablesWithDefaults(Map<String, String> variablesWithDefaults) {
            response.variablesWithDefaults = variablesWithDefaults;
            return this;
        }
        
        public Builder missingVariables(List<String> missingVariables) {
            response.missingVariables = missingVariables;
            return this;
        }
        
        public Builder hasVariables(boolean hasVariables) {
            response.hasVariables = hasVariables;
            return this;
        }
        
        public SubstitutionResponse build() {
            return response;
        }
    }
}
