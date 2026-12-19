package com.mfano.mems.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Staff;

public interface StaffRepository extends JpaRepository<Staff, Long> {

        List<Staff> findByReferenceContaining(String key);

        List<Staff> findByBranch(Long b);

        List<Staff> findByBranchAndActive(Long id, boolean b);

        List<Staff> findByBranchOrderByCreatedAtDesc(Long branch);

        @Query("""
                            SELECT DISTINCT s
                            FROM Staff s
                            WHERE s.branch = :auth
                              AND s.createdAt >= :start
                              AND s.createdAt < :end

                        """)
        List<Staff> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
                        @Param("auth") Long auth);

        Staff findByStaffNumber(String key);

        Integer countByBranchAndActiveAndJobType(Long id, boolean active, String string);

        Staff findByReference(Long key);

        @Query("""
                            SELECT DISTINCT s
                            FROM Staff s
                            WHERE s = :start
                              AND s.createdAt >= :end

                        """)
        boolean findStaffByCreatedAt(@Param("start") Staff start, @Param("end") LocalDateTime end);

}
