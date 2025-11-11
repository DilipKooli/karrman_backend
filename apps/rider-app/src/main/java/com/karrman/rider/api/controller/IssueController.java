package com.karrman.rider.api.controller;

import com.karrman.rider.domain.Issue;
import com.karrman.rider.service.IssueService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/issue")
@Tag(name = "Issues", description = "Support issues and messaging")
public class IssueController {

    private final IssueService issueService;
    public IssueController(IssueService issueService) { this.issueService = issueService; }

    @PostMapping("/create")
    @Operation(summary = "Create issue", description = "Creates a new support issue for a booking/rider")
    public ResponseEntity<Issue> createIssue(@RequestBody Issue issue) {
        return ResponseEntity.ok(issueService.createIssue(issue));
    }

    @PostMapping("/{issueId}/message")
    @Operation(summary = "Add issue message", description = "Appends a chat message to an issue thread")
    public ResponseEntity<Issue> addMessage(@PathVariable UUID issueId,
                                            @RequestParam String from,
                                            @RequestParam String text) {
        return ResponseEntity.ok(issueService.addMessage(issueId, from, text));
    }

    @GetMapping("/{issueId}")
    @Operation(summary = "Get issue", description = "Retrieves an issue by id")
    public ResponseEntity<Issue> getIssue(@PathVariable UUID issueId) {
        return ResponseEntity.ok(issueService.getIssue(issueId));
    }

    @GetMapping("/rider/{riderId}")
    @Operation(summary = "List rider issues", description = "Lists all issues for a rider")
    public ResponseEntity<List<Issue>> getRiderIssues(@PathVariable UUID riderId) {
        return ResponseEntity.ok(issueService.getIssuesByRider(riderId));
    }

    @PostMapping("/{issueId}/close")
    @Operation(summary = "Close issue", description = "Closes an issue")
    public ResponseEntity<Issue> closeIssue(@PathVariable UUID issueId) {
        return ResponseEntity.ok(issueService.closeIssue(issueId));
    }
}
