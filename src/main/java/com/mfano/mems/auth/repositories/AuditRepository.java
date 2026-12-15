package com.mfano.mems.auth.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.auth.models.AuditEntry;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {

        List<AuditEntry> findByAction(String action);

        List<AuditEntry> findByBranchAndActionContaining(Long branch, String action);

        List<AuditEntry> findByActionContaining(String string);

        List<AuditEntry> findAllByOrderByCreatedAtDesc();

        @Query("""
                            SELECT DISTINCT a
                            FROM AuditEntry a
                            WHERE a.createdAt >= :start
                              AND a.createdAt < :end

                        """)
        List<AuditEntry> findBetweenAll(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

        @Query("""
                            SELECT DISTINCT a
                            FROM AuditEntry a
                            WHERE a.branch = :auth
                              AND a.createdAt >= :start
                              AND a.createdAt < :end

                        """)
        List<AuditEntry> findBetweenBranch(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
                        @Param("auth") Long auth);

        List<AuditEntry> findTop10ByBranchOrderByCreatedAtDesc(Long id);
}
