package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

@Service
public class LeaderboardService {
    private final StudentSessionRepository sessionRepo;

    public LeaderboardService(StudentSessionRepository sessionRepo){
        this.sessionRepo = sessionRepo;
    }

    public List<StudentSession> getLeaderboard(Long contestId){
        List<StudentSession> sessions = sessionRepo.findAll().stream()
                .filter(s -> s.getContest().getId().equals(contestId))
                .sorted((a,b)-> Integer.compare(b.getTotalScore(), a.getTotalScore()))
                .toList();
        return sessions;
    }
}
