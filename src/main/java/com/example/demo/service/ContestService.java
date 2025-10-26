package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

@Service
public class ContestService {
    private final ContestRepository contestRepo;
    private final StudentSessionRepository sessionRepo;

    public ContestService(ContestRepository contestRepo, StudentSessionRepository sessionRepo){
        this.contestRepo = contestRepo;
        this.sessionRepo = sessionRepo;
    }

    public StudentSession createSession(String contestId, String studentName){
        Contest contest = contestRepo.findByContestId(contestId).orElseThrow();
        StudentSession session = new StudentSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setStudentName(studentName);
        session.setContest(contest);
        sessionRepo.save(session);
        return session;
    }

    public Contest getContest(String contestId){
        return contestRepo.findByContestId(contestId).orElseThrow();
    }
}
