package com.mfano.mems.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfano.mems.models.Marks;
import com.mfano.mems.models.Staff;

public interface MarkRepository extends JpaRepository<Marks, Long>{

    List<Marks> findByStudentAndExam(Long student, Long exam);

    List<Marks> findByExamAndSubject(Long exam, Long subject);

    Marks findByStudentAndExamAndSubject(Long student, Long exam, Long subject);

    Marks findByStudentAndExamAndSubjectAndGrade(Long student, Long exam, Long subject, Long grade);

    List<Marks> findByGradeAndExam(Long grade, Long exam);

    List<Marks> findByBranch(Long branch);
    
}
