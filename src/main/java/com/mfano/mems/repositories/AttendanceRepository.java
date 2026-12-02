package com.mfano.mems.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Attendance;
import com.mfano.mems.models.Book;
import com.mfano.mems.models.Staff;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByBranch(Long b);

    List<Attendance> findByBranchAndStaff(Long id, Staff byId);

    Book findByReference(Long attendance);

    Attendance findByStaffAndCreatedAt(Staff byId, LocalDate selectedDate);

    @Query("""
                SELECT DISTINCT a
                FROM Attendance a
                WHERE a.branch = :auth
                  AND a.createdAt >= :start
                  AND a.createdAt < :end

            """)
    Attendance findByStaff(@Param("staff") Staff staff, @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("auth") Long auth);

    @Query("""
                SELECT DISTINCT a
                FROM Attendance a
                WHERE a.branch = :auth
                  AND a.createdAt >= :start
                  AND a.createdAt < :end

            """)
    List<Attendance> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("auth") Long auth);
}
