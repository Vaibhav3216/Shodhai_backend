package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;



@Service
public class SubmissionService {
    private final SubmissionRepository submissionRepo;
    private final StudentSessionRepository sessionRepo;
    private final JudgeService judgeService; 

    public SubmissionService(SubmissionRepository submissionRepo,
                             StudentSessionRepository sessionRepo,
                             JudgeService judgeService) {
        this.submissionRepo = submissionRepo;
        this.sessionRepo = sessionRepo;
        this.judgeService = judgeService;
    }

    public Submission createSubmission(String sessionId, Problem problem, String sourceCode) {
        StudentSession session = sessionRepo.findBySessionId(sessionId).orElseThrow();
        Submission submission = new Submission();
        submission.setStudentSession(session);
        submission.setProblem(problem);
        submission.setSourceCode(sourceCode);
        submission.setStatus("Pending");
        submissionRepo.save(submission);

        
        session.getSubmissions().add(submission);
        sessionRepo.save(session);

        
        processSubmission(submission);

        return submission;
    }

    public Submission getSubmission(String submissionId) {
        return submissionRepo.findBySubmissionId(submissionId).orElseThrow();
    }

    
    public void processSubmission(Submission submission) {
        try {
            Problem problem = submission.getProblem();
            var result = judgeService.judgeJavaSubmission(
                    submission.getSourceCode(),
                    problem.getInputTestCases(),
                    problem.getExpectedOutputs(),
                    2000 
            );

            submission.setStatus(result.status);
            submission.setScore("Accepted".equals(result.status) ? 1 : 0);
            submission.setResultDetails(result.details);
            submissionRepo.save(submission);

            StudentSession session = submission.getStudentSession();
            session.setTotalScore(session.getSubmissions()
                .stream()
                .mapToInt(Submission::getScore)
                .sum());
            sessionRepo.save(session);

        } catch (Exception e) {
            submission.setStatus("Error");
            submission.setResultDetails(e.getMessage());
            submissionRepo.save(submission);
        }
    }
}

