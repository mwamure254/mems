package com.mfano.mems.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.models.Fees;

public interface FeesRepository extends JpaRepository<Fees, Long>{

    List<Fees> findByBranchOrderByCreatedAtDesc(Long b);

    List<Fees> findByNameContaining(String key);

    boolean existsByNameAndTerm(Long grade, Term t);

    List<Fees> findByGrade(Long id);

    Fees findByGradeAndTerm(Long grade, Term t);
    
}
