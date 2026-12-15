package com.mfano.mems.auth.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import com.mfano.mems.auth.models.AuditEntry;
import com.mfano.mems.auth.repositories.AuditRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {
     private final AuditRepository repo;

    public void record(Long b, String action, String status, String details) {
        AuditEntry entry = new AuditEntry();
        entry.setBranch(b);
        entry.setAction(action);
        entry.setStatus(status);
        entry.setDetails(details);
        repo.save(entry);
    }

    public List<AuditEntry> findAll() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    public List<AuditEntry> findByBranch(Long id) {
        return findAll().stream()
        .filter(entry -> entry.getBranch() == id )
        .toList();
    }

    public List<AuditEntry> findByAction(String action) {
        return repo.findByActionContaining(action);
    }

    public List<AuditEntry> findByBranchAndActionContaining(Long b, String act) {
        return repo.findByBranchAndActionContaining(b,"USER_LOG");
    }

    public void deleteById(Long id) {
        repo.deleteById(id);
    }

    public void deleteAll() {
        repo.deleteAll();
    }

    public AuditEntry findById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public void updateAuditEntry(Long id, AuditEntry updatedEntry) {
        AuditEntry existingEntry = repo.findById(id).orElse(null);
        if (existingEntry != null) {
            existingEntry.setAction(updatedEntry.getAction());
            existingEntry.setDetails(updatedEntry.getDetails());
            repo.save(existingEntry);
        }
    }

    public void createAuditEntry(AuditEntry entry) {
        repo.save(entry);
    }

    public List<AuditEntry> findByCreatedBy(String performedBy) {
        return repo.findAll().stream()
                .filter(entry -> entry.getCreatedBy().equals(performedBy))
                .toList();
    }

    public List<AuditEntry> findByDetailsContaining(String keyword) {
        return repo.findAll().stream()
                .filter(entry -> entry.getDetails() != null && entry.getDetails().contains(keyword))
                .toList();
    }

    public List<AuditEntry> findByActionAndCreatedBy(String action, String performedBy) {
        return repo.findAll().stream()
                .filter(entry -> entry.getAction().equals(action) && entry.getCreatedBy().equals(performedBy))
                .toList();
    }

    public List<AuditEntry> getAuditFilterAll(String filter) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;

        // use equalsIgnoreCase so "day", "Day", "DAY" all work
        if ("day".equalsIgnoreCase(filter)) {
            start = today.atStartOfDay();
            end = today.plusDays(1).atStartOfDay();
        } else if ("month".equalsIgnoreCase(filter)) {
            LocalDate firstOfMonth = today.withDayOfMonth(1);
            start = firstOfMonth.atStartOfDay();
            end = firstOfMonth.plusMonths(1).atStartOfDay();
        } else if ("year".equalsIgnoreCase(filter)) {
            LocalDate firstOfYear = today.withDayOfYear(1);
            start = firstOfYear.atStartOfDay();
            end = firstOfYear.plusYears(1).atStartOfDay();
        } else {
            return repo.findAllByOrderByCreatedAtDesc(); // fallback to all
        }

        return repo.findBetweenAll(start, end);
    }

    public List<AuditEntry> getAuditFilterBranch(Long id, String filter) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;

        // use equalsIgnoreCase so "day", "Day", "DAY" all work
        if ("day".equalsIgnoreCase(filter)) {
            start = today.atStartOfDay();
            end = today.plusDays(1).atStartOfDay();
        } else if ("month".equalsIgnoreCase(filter)) {
            LocalDate firstOfMonth = today.withDayOfMonth(1);
            start = firstOfMonth.atStartOfDay();
            end = firstOfMonth.plusMonths(1).atStartOfDay();
        } else if ("year".equalsIgnoreCase(filter)) {
            LocalDate firstOfYear = today.withDayOfYear(1);
            start = firstOfYear.atStartOfDay();
            end = firstOfYear.plusYears(1).atStartOfDay();
        } else {
            return repo.findByBranchAndActionContaining(id,"USER_LOG"); // fallback to all
        }

        return repo.findBetweenBranch(start, end, id);
    }

    public List<AuditEntry> getRecent(Long id) {
        return repo.findTop10ByBranchOrderByCreatedAtDesc(id);
    }
}
