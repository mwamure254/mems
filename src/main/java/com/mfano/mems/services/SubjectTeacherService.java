package com.mfano.mems.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.models.Staff;
import com.mfano.mems.models.SubjectTeacher;
import com.mfano.mems.repositories.SubjectTeacherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubjectTeacherService {
    private final SubjectTeacherRepository subjectTeacherRepository;
    private final AuditService auditService;

    public List<SubjectTeacher> findAll() {
        return subjectTeacherRepository.findAll();
    }

    public List<SubjectTeacher> findByBranch(Long b) {
        return subjectTeacherRepository.findByBranchOrderByCreatedAtDesc(b);
    }

    public List<SubjectTeacher> findByBranchAndGrade(Long b, Long g) {
        return subjectTeacherRepository.findByBranchAndGradeOrderByCreatedAtDesc(b, g);
    }

    public SubjectTeacher findById(Long id) {
        return subjectTeacherRepository.findById(id).orElse(null);
    }

    public boolean existsByGradeAndTeacherAndSubject(Long grade, Long teacher) {
        return subjectTeacherRepository.existsByGradeAndTeacherAndActive(grade, teacher, true);
    }

    public SubjectTeacher findByGradeAndTeacher(Long branch, Grade grade, Staff teacher, Subject subject) {
        return subjectTeacherRepository.findByBranchAndGradeAndTeacherAndSubjectAndActive(branch, grade, teacher, subject, true);
    }

    public void save(Long branch, SubjectTeacher entity, RedirectAttributes red) {
        if (entity != null) {

            if (findByGradeAndTeacher(branch, entity.getGrade(), entity.getTeacher(), entity.getSubject()) == null) {
                entity.setActive(true);
                auditService.record(branch, "ADD_SUBJECT_TEACHER", "SUCCESS",
                        "Added SubjectTeacher to: " + entity.getGrade().getName());
                subjectTeacherRepository.save(entity);
                red.addFlashAttribute("message", "subjectTeacher added successfully!");
            } else {
                red.addFlashAttribute("error", "subjectTeacher already exist for the grade.");
            }

        } else {
            red.addFlashAttribute("error", "Invalid teacher object.");
        }
    }

    public void update(Long id, SubjectTeacher entity, RedirectAttributes redirectAttributes, Long id2) {
        SubjectTeacher existing = findById(id);
        if (existing != null) {
            existing.setGrade(entity.getGrade());
            existing.setTeacher(entity.getTeacher());
            existing.setSubject(entity.getSubject());
            subjectTeacherRepository.save(existing);
            auditService.record(id2, "UPDATE_SUBJECT_TEACHER", "SUCCESS",
                    "Updated Subject teacher of : " + existing.getGrade().getName());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "SubjectTeacher updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "SubjectTeacher details not found.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        SubjectTeacher existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            subjectTeacherRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_subject_tecaher", "SUCCESS",
                        "activate subject_teacher of " + existing.getGrade().getName());
                red.addFlashAttribute(
                        "message",
                        "SubjectTeacher instance activated successfully.");
            } else {
                auditService.record(branch, "deactivate_subject_teacher", "SUCCESS",
                        "activate class_teacher of " + existing.getGrade().getName());
                red.addFlashAttribute(
                        "message",
                        "subjectTeacher deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "SubjectTeacher details not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long id2) {
        SubjectTeacher existing = findById(id);
        if (existing != null) {
            subjectTeacherRepository.deleteById(id);
            auditService.record(id2, "Remove_Subject_Teacher", "SUCCESS", "Deleted subjectTeacher id = " + id);

            red.addFlashAttribute(
                    "message",
                    "SubjectTeacher deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "SubjectTeacher details not found.");
        }
        subjectTeacherRepository.deleteById(id);
    }
}
