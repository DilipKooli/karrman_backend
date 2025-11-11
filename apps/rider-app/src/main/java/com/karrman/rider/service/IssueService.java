package com.karrman.rider.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.karrman.rider.domain.Issue;
import com.karrman.rider.repository.IssueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IssueService(IssueRepository issueRepository) {
        this.issueRepository = issueRepository;
    }

    @Transactional
    public Issue createIssue(Issue issue) {
        issue.setStatus("OPEN");
        issue.setCreatedAt(Instant.now());
        issue.setUpdatedAt(Instant.now());
        return issueRepository.save(issue);
    }

    @Transactional
    public Issue addMessage(UUID issueId, String from, String text) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        try {
            List<Map<String, Object>> msgs = objectMapper.readValue(
                    issue.getMessages(), new TypeReference<>() {});
            msgs.add(Map.of("from", from, "text", text, "timestamp", Instant.now().toString()));
            issue.setMessages(objectMapper.writeValueAsString(msgs));
            issue.setUpdatedAt(Instant.now());
        } catch (Exception e) {
            throw new RuntimeException("Error updating messages", e);
        }
        return issueRepository.save(issue);
    }

    public List<Issue> getIssuesByRider(UUID riderId) {
        return issueRepository.findByRiderId(riderId);
    }

    public Issue getIssue(UUID id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found"));
    }

    @Transactional
    public Issue closeIssue(UUID id) {
        Issue issue = getIssue(id);
        issue.setStatus("CLOSED");
        issue.setUpdatedAt(Instant.now());
        return issueRepository.save(issue);
    }
}
