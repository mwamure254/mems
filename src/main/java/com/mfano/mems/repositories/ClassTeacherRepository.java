package com.mfano.mems.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.models.ClassTeacher;

public interface ClassTeacherRepository extends JpaRepository<ClassTeacher, Long>{

    List<ClassTeacher> findByBranchOrderByCreatedAtDesc(Long b);

    boolean existsByGradeAndActive(Long grade, boolean b);

    ClassTeacher findByBranchAndGrade(Long branch, Grade grade);
    
}
