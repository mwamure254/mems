package com.mfano.mems.repositories;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByBranch(Long id);

    List<Student> findByGrade(Long id);

    Integer countByBranchAndGrade(Long branch, Long grade);

    Integer countByBranchAndGradeAndActive(Long branch, Long grade, boolean active);

    Integer countByBranchAndActive(Long branch, boolean active);

    List<Student> findByBranchAndActive(Long id, boolean b);

    Student findByReference(Long student);

    List<Student> findTop10ByOrderByCreatedAtDesc();

    @Query("""
                SELECT DISTINCT s
                FROM Student s
                WHERE s.branch = :auth
                  AND s.createdAt >= :start
                  AND s.createdAt < :end

            """)
    List<Student> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("auth") Long auth);

    List<Student> findByBranchOrderByCreatedAtDesc(Long branch);

}
