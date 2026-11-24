package com.mfano.mems.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Borrowing;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findByBranch(Long b);

    @Query("""
                SELECT DISTINCT br
                FROM Borrowing br
                WHERE br.branch = :auth
                  AND br.createdAt >= :start
                  AND br.createdAt < :end

            """)
    List<Borrowing> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("auth") Long auth);

    List<Borrowing> findByBranchOrderByCreatedAtDesc(Long branch);

}
