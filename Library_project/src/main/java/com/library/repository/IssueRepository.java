package com.library.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.library.model.IssueRecord;

public class IssueRepository {
    private final Map<String, IssueRecord> issues = new ConcurrentHashMap<>();

    public IssueRecord save(IssueRecord record) {
        issues.put(record.getId(), record);
        return record;
    }

    public Optional<IssueRecord> findById(String id) {
        return Optional.ofNullable(issues.get(id));
    }

    public List<IssueRecord> findAll() {
        return new ArrayList<>(issues.values());
    }

    public List<IssueRecord> findActiveByBookId(String bookId) {
        return issues.values().stream()
                .filter(issue -> issue.getBookId().equals(bookId) && !issue.isReturned())
                .collect(Collectors.toList());
    }

    public List<IssueRecord> findActiveByUserId(String userId) {
        return issues.values().stream()
                .filter(issue -> issue.getUserId().equals(userId) && !issue.isReturned())
                .collect(Collectors.toList());
    }
}

