package com.example.demo.model;

import jakarta.persistence.*;
import java.util.List;
import lombok.Data;

@Data
@Entity
public class Problem {
    @Id @GeneratedValue
    private Long id;
    private String code;
    private String title;
    private String statement;

    @ElementCollection
    private List<String> inputTestCases;
    @ElementCollection
    private List<String> expectedOutputs;

    private int timeLimitMillis = 2000;

    // getters & setters
}
