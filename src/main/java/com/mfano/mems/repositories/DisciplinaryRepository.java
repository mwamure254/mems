package com.mfano.mems.repositories;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Disciplinary;

public interface DisciplinaryRepository extends JpaRepository<Disciplinary , Long>{

    List<Disciplinary> findByReferenceContaining(String key);

    List<Disciplinary> findByBranch(Long b);

    List<Disciplinary> findByBranchAndActive(Long id, boolean b);

    Collection<Disciplinary> findTop10ByOrderByCreatedAtDesc();

    List<Disciplinary> findByBranchOrderByCreatedAtDesc(Long id);
    @Query("""
                SELECT DISTINCT d
                FROM Disciplinary d
                WHERE d.branch = :auth
                  AND d.createdAt >= :start
                  AND d.createdAt < :end

            """)
    List<Disciplinary> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("auth") Long auth);
    
}
