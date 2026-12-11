package com.mfano.mems.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;
import com.mfano.mems.models.Remarks;

public interface RemarkRepository extends JpaRepository<Remarks, Long>{

    Remarks findByReference(Long remark);

    List<Remarks> findByLevelContaining(String key);

    List<Remarks> findByBranch(Long b);

    Remarks findByBranchAndLevelAndActiveAndGradeAndSubject(Long b, String name, boolean staff, Grade grade, Subject subject);

    Remarks findByBranchAndLevel(Long b, String name);
    
}
