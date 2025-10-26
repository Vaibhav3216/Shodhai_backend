package com.example.demo.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;
import lombok.Data;

@Data
@Entity
public class StudentSession {
    @Id @GeneratedValue
    private Long id;
    private String sessionId;
    private String studentName;

    @ManyToOne
    private Contest contest;

    @OneToMany(mappedBy = "studentSession", cascade = CascadeType.ALL)
    private List<Submission> submissions = new ArrayList<>();

    private int totalScore = 0;

    // getters & setters
}
