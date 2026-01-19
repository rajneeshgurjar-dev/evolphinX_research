package com.example.semantic_search.dto;

public class CreateFaqRequest {

    private String question;
    private String answer;

    public CreateFaqRequest() {
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}