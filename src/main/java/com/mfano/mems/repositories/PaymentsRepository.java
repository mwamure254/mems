package com.mfano.mems.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.models.Payment;

public interface PaymentsRepository extends JpaRepository<Payment, Long>{

    List<Payment> findByBranch(Long branch);

    List<Payment> findByStudent(Long student);

    List<Payment> findByBranchAndTerm(Long branch, Term term);

    List<Payment> findByBranchAndTypeAndTerm(Long branch, String type, Term term);
    
}
