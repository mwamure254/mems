package com.mfano.mems.repositories;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.models.Payment;

public interface PaymentsRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBranch(Long branch);

    List<Payment> findByBranchAndTerm(Long branch, Term term);

    List<Payment> findByBranchAndTypeAndTerm(Long branch, String type, Term term);

    List<Payment> findByBranchOrderByCreatedAtDesc(Long branch);

    @Query("""
                SELECT DISTINCT p
                FROM Payment p
                WHERE p.branch = :auth
                  AND p.createdAt >= :start
                  AND p.createdAt < :end

            """)
    List<Payment> findBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end,
            @Param("auth") Long auth);

    List<Payment> findByTypeOrderByCreatedAtDesc(String string);

    List<Payment> findByActiveOrderByCreatedAtDesc(boolean b);

    List<Payment> findByBranchAndStudent(Long branch, Long student);

    @Query("""
                SELECT COALESCE(SUM(p.invoiceAmount), 0)
                FROM Payment p
                WHERE p.student = :student
            """)
    BigDecimal sumStudentInvoice(@Param("student") Long student);

    @Query("""
                SELECT COALESCE(SUM(p.amountPaid), 0)
                FROM Payment p
                WHERE p.student = :student
            """)
    BigDecimal sumStudentPaid(@Param("student") Long student);

    @Query("""
                SELECT COALESCE(SUM(p.invoiceAmount), 0)
                FROM Payment p
                WHERE p.branch = :auth
            """)
    BigDecimal sumBranchInvoice(@Param("auth") Long auth);

    @Query("""
                SELECT COALESCE(SUM(p.amountPaid), 0)
                FROM Payment p
                WHERE p.branch = :auth
            """)
    BigDecimal sumBranchPaid(@Param("auth") Long auth);

    Payment findByBranchAndReference(Long branch, Long ref);
}
