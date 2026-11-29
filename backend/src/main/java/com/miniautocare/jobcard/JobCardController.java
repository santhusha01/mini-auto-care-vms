package com.miniautocare.jobcard;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/job-cards")
public class JobCardController {

    private final JobCardService jobCardService;

    public JobCardController(JobCardService jobCardService) {
        this.jobCardService = jobCardService;
    }

    @GetMapping
    public ResponseEntity<List<JobCard>> getAllJobCards() {
        return ResponseEntity.ok(jobCardService.getAllJobCards());
    }

    @PostMapping
    public ResponseEntity<JobCard> createJobCard(@RequestBody JobCardRequest request) {
        return ResponseEntity.ok(jobCardService.createJobCard(request));
    }
}