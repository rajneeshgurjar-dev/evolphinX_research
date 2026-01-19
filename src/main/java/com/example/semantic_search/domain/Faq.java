package com.example.semantic_search.domain;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "faqs")
public class Faq {

    @Id
    private ObjectId id;

    private String question;
    private String answer;

    public Faq() {}

    public Faq(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public ObjectId getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}