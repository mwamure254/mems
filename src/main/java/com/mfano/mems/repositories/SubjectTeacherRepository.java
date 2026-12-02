package com.mfano.mems.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;
import com.mfano.mems.models.Staff;
import com.mfano.mems.models.SubjectTeacher;

public interface SubjectTeacherRepository extends JpaRepository<SubjectTeacher, Long>{

    List<SubjectTeacher> findByBranchOrderByCreatedAtDesc(Long b);

    boolean existsByGradeAndTeacherAndActive(Long grade, Long teacher, boolean b);

    List<SubjectTeacher> findByBranchAndGradeOrderByCreatedAtDesc(Long b, Long g);

    SubjectTeacher findByBranchAndGradeAndTeacherAndSubjectAndActive(Long branch, Grade grade, Staff teacher, Subject subject, boolean active);

}
