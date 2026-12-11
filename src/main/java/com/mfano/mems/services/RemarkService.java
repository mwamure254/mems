package com.mfano.mems.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.models.Remarks;
import com.mfano.mems.repositories.RemarkRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RemarkService {
    private final RemarkRepository remarkRepository;
    private final GradeService gradeRepository;
    private final AuditService auditService;

    public List<Remarks> findAll() {
        return remarkRepository.findAll();
    }

    public Remarks findForSubject(Long id, String name, Grade grade, Subject subject) {
        return remarkRepository.findByBranchAndLevelAndActiveAndGradeAndSubject(id, name, true, grade, subject);
    }

    public List<Remarks> findForSubjectInGrade(Long id, Long grade) {
        return findByBranch(id).stream()
                .filter(entry -> entry.getGrade() == gradeRepository.findById(grade) && entry.getSubject() != null)
                .toList();
    }

    public Remarks findActiveForSubject(Long id, String name, Grade grade, Subject subject) {
        return remarkRepository.findByBranchAndLevelAndActiveAndGradeAndSubject(id, name, true, grade, subject);
    }

    public List<Remarks> findForSubject(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.getGrade() != null && entry.getSubject() != null)
                .toList();
    }

    public Remarks findActiveForClass(Long id, String name, Grade grade) {
        return remarkRepository.findByBranchAndLevelAndActiveAndGradeAndSubject(id, name, true, grade, null);
    }

    public List<Remarks> findForClassIn(Long id, Long grade) {
        return findByBranch(id).stream()
                .filter(entry -> entry.getGrade() == gradeRepository.findById(grade) && entry.getSubject() == null)
                .toList();
    }

    public List<Remarks> findForClass(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.getGrade() != null && entry.getSubject() == null)
                .toList();
    }

    public Remarks findActiveForSchool(Long id, String name) {
        return remarkRepository.findByBranchAndLevelAndActiveAndGradeAndSubject(id, name, true, null, null);
    }

    public List<Remarks> findForSchool(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.getGrade() == null && entry.getSubject() == null)
                .toList();
    }

    public List<Remarks> findAllByName(String key) {
        return remarkRepository.findByLevelContaining(key);
    }

    public Remarks findByBranchAndName(Long b, String name) {
        return remarkRepository.findByBranchAndLevel(b, name);
    }

    public List<Remarks> findByBranch(Long b) {
        return remarkRepository.findByBranch(b);
    }

    public Remarks findById(Long id) {
        return remarkRepository.findById(id).orElse(null);
    }

    public Remarks findByReference(Long remark) {
        return remarkRepository.findByReference(remark);
    }

    public void save(Long branch, Remarks entity, RedirectAttributes red) {
        if (entity != null) {
                entity.setActive(true);
                auditService.record(branch, "CREATE_REMARKS", "SUCCESS", "Created Remarks: " + entity.getLevel());
                red.addFlashAttribute("message", "Remarks created successfully!");
                remarkRepository.save(entity);
            } else {
            red.addFlashAttribute("error", "Invalid Remarks object.");
        }
    }

    public void update(Long id, String entity, RedirectAttributes redirectAttributes, Long branch) {
        Remarks existing = findById(id);
        if (entity != null) {
            existing.setRemark(entity);
            remarkRepository.save(existing);
            auditService.record(branch, "UPDATE_REMARKS", "SUCCESS", "Updated Remark : " + existing.getLevel());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Remarks updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Remarks not found.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Remarks existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            remarkRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_remarks", "SUCCESS", "activate Remarks " + existing.getLevel());
                red.addFlashAttribute(
                        "message",
                        "Remarks activated successfully.");
            } else {
                auditService.record(branch, "deactivate_remarks", "SUCCESS",
                        "activate Remarks " + existing.getLevel());
                red.addFlashAttribute(
                        "message",
                        "Remarks deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Remarks not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long branch) {
        Remarks existing = findById(id);
        if (existing != null) {
            remarkRepository.deleteById(id);
            auditService.record(branch, "delete_remark", "SUCCESS", "Deleted Remarks id =" + id);

            red.addFlashAttribute(
                    "message",
                    "Remarks deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "Remarks not found.");
        }
    }
}
