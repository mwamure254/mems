package com.mfano.mems.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.models.ClassTeacher;
import com.mfano.mems.repositories.ClassTeacherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClassTeacherService {
    private final ClassTeacherRepository classTeacherRepository;
    private final AuditService auditService;
    private final GradeService gradeService;

     public List<ClassTeacher> findAll() {
        return classTeacherRepository.findAll();
    }

    public List<ClassTeacher> findByBranch(Long b) {
        return classTeacherRepository.findByBranchOrderByCreatedAtDesc(b);
    }

    public ClassTeacher findById(Long id) {
        return classTeacherRepository.findById(id).orElse(null);
    }

    public boolean existsByGradeAndActive(Long grade) {
        return classTeacherRepository.existsByGradeAndActive(grade, true);
    }

    public ClassTeacher findByGrade(Long branch, Long grade){
        return classTeacherRepository.findByBranchAndGrade(branch, gradeService.findById(grade));
    }

    public List<ClassTeacher> findFilter(Long branch, Long grade){
        return findByBranch(branch).stream()
        .filter(entry -> entry.getGrade().getId() == grade && entry.isActive() == true)
        .toList();
    }

    public void save(Long branch, ClassTeacher entity, RedirectAttributes red) {
        if (entity != null) {

            if (findByGrade(branch, entity.getGrade().getId()) == null) {
                entity.setActive(true);
                auditService.record(branch, "ADD_CLASS_TEACHER", "SUCCESS", "Added ClassTeacher to: " + entity.getGrade().getName());
                classTeacherRepository.save(entity);
                red.addFlashAttribute("message", "ClassTeacher added successfully!");
            } else {
                red.addFlashAttribute("error", "ClassTeacher already exist for the grade.");
            }

        } else {
            red.addFlashAttribute("error", "Invalid teacher object.");
        }
    }

    public void update(Long id, ClassTeacher entity, RedirectAttributes redirectAttributes, Long id2) {
        ClassTeacher existing = findById(id);
        if (existing != null) {
            existing.setGrade(entity.getGrade());
            existing.setTeacher(entity.getTeacher());
            classTeacherRepository.save(existing);
            auditService.record(id2, "UPDATE_CLASS_TEACHER", "SUCCESS", "Updated Class teacher of : " + existing.getGrade().getName());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "ClassTeacher updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "ClassTeacher details not found.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        ClassTeacher existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            classTeacherRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_class_tecaher", "SUCCESS", "activate class_teacher of " + existing.getGrade().getName());
                red.addFlashAttribute(
                        "message",
                        "ClassTeacher instance activated successfully.");
            } else {
                auditService.record(branch, "deactivate_class_teacher", "SUCCESS",
                        "activate class_teacher of " + existing.getGrade().getName());
                red.addFlashAttribute(
                        "message",
                        "ClassTeacher deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "ClassTeacher details not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long id2) {
        ClassTeacher existing = findById(id);
        if (existing != null) {
            classTeacherRepository.deleteById(id);
            auditService.record(id2, "Remove_Class_Teacher", "SUCCESS", "Deleted ClassTeacher id = " + id);

            red.addFlashAttribute(
                    "message",
                    "ClassTeacher deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "ClassTeacher details not found.");
        }
        classTeacherRepository.deleteById(id);
    }
}
