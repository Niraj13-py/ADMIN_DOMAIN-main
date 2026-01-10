package com.drugmanagement.dto;

import java.util.List;

public class AutoValidationResponse {
    private Integer score;
    private List<String> issues;
    
    public AutoValidationResponse() {
    }
    
    public AutoValidationResponse(Integer score, List<String> issues) {
        this.score = score;
        this.issues = issues;
    }
    
    public Integer getScore() {
        return score;
    }
    
    public void setScore(Integer score) {
        this.score = score;
    }
    
    public List<String> getIssues() {
        return issues;
    }
    
    public void setIssues(List<String> issues) {
        this.issues = issues;
    }
}
