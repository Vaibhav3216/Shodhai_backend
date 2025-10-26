package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.ProblemRepository;
import com.example.demo.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ContestController {

    private final ContestService contestService;
    private final SubmissionService submissionService;
    private final LeaderboardService leaderboardService;
    private final ProblemRepository problemRepo;

    public ContestController(ContestService contestService, SubmissionService submissionService,
                             LeaderboardService leaderboardService, ProblemRepository problemRepo){
        this.contestService = contestService;
        this.submissionService = submissionService;
        this.leaderboardService = leaderboardService;
        this.problemRepo = problemRepo;
    }

    // join contest + create session
    @GetMapping("/contests/{contestId}")
    public Contest joinContest(@PathVariable String contestId, @RequestParam String studentName){
        contestService.createSession(contestId, studentName);
        return contestService.getContest(contestId);
    }

    // submit code
    @PostMapping("/submissions")
    public Submission submitCode(@RequestParam String sessionId,
                                 @RequestParam Long problemId,
                                 @RequestBody String sourceCode){
        Problem problem = problemRepo.findById(problemId).orElseThrow();
        Submission submission = submissionService.createSubmission(sessionId, problem, sourceCode);
        submissionService.processSubmission(submission); 
        return submission;
    }

    // fetch submission status
    @GetMapping("/submissions/{submissionId}")
    public Submission getSubmission(@PathVariable String submissionId){
        return submissionService.getSubmission(submissionId);
    }

    // fetch leaderboard
    @GetMapping("/contests/{contestId}/leaderboard")
    public List<StudentSession> getLeaderboard(@PathVariable Long contestId){
        return leaderboardService.getLeaderboard(contestId);
    }
}
