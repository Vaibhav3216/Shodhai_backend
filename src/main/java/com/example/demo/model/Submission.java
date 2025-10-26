package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
@Entity
public class Submission {
    @Id @GeneratedValue
    private Long id;
    private String submissionId = UUID.randomUUID().toString();

    @ManyToOne
    private StudentSession studentSession;

    @ManyToOne
    private Problem problem;

    private String sourceCode;
    private String status = "Pending"; // Pending, Running, Accepted, Wrong Answer
    private long durationMillis = 0;
    private int score = 0;
    private String ResultDetails ;

    private LocalDateTime createdAt = LocalDateTime.now();

    // getters & setters
}
