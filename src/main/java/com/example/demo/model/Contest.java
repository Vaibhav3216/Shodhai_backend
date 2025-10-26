package com.example.demo.model;

import jakarta.persistence.*;
import java.util.List;
import lombok.Data;

@Data
@Entity
public class Contest {
    @Id @GeneratedValue
    private Long id;
    private String contestId;
    private String title;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Problem> problems;

    // getters & setters
}
