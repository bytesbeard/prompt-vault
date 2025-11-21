package com.promptvault.dto;

import java.util.Map;

public class SubstitutionRequest {
    
    private Map<String, String> variables;
    
    public SubstitutionRequest() {
    }
    
    public SubstitutionRequest(Map<String, String> variables) {
        this.variables = variables;
    }
    
    public Map<String, String> getVariables() {
        return variables;
    }
    
    public void setVariables(Map<String, String> variables) {
        this.variables = variables;
    }
}
