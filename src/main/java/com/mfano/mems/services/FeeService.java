package com.mfano.mems.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.models.Fees;
import com.mfano.mems.repositories.FeesRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeeService {
    private final FeesRepository feesRepository;
    private final AuditService auditService;

    public List<Fees> findAll() {
        return feesRepository.findAll();
    }

    public List<Fees> findAllByName(String key) {
        return feesRepository.findByNameContaining(key);
    }

    public List<Fees> findByBranch(Long b) {
        return feesRepository.findByBranchOrderByCreatedAtDesc(b);
    }

    public Fees findById(Long id) {
        return feesRepository.findById(id).orElse(null);
    }

    public boolean existsByGradeAndTerm(Long grade, Term t) {
        return feesRepository.existsByNameAndTerm(grade, t);
    }

    public List<Fees> findByGradeAndTerm(Long branch, Long grade, Term t){
        return findByBranch(branch).stream()
        .filter(entry -> entry.getGrade() == grade && entry.getTerm() == t)
        .toList();
    }

    public List<Fees> findByGrade(Long branch, Long grade){
        return findByBranch(branch).stream()
        .filter(entry -> entry.getGrade() == grade && entry.isActive() == true)
        .toList();
    }

    public List<Fees> getFilter(Long id, Long filter) {

        if (filter != null) {
            return feesRepository.findByGrade(filter);
        } else {
            return feesRepository.findByBranchOrderByCreatedAtDesc(id); // fallback to all
        }
    }

    public void save(Long branch, Fees entity, RedirectAttributes red) {
        if (entity != null) {

            if (findByGradeAndTerm(branch, entity.getGrade(), entity.getTerm()) == null) {
                entity.setActive(true);
                auditService.record(branch, "CREATE_FEES", "SUCCESS", "Created fees: " + entity.getName());
                feesRepository.save(entity);
                red.addFlashAttribute("message", "Fees created successfully!");
            } else {
                red.addFlashAttribute("error", "Fees already exist for the grade.");
            }

        } else {
            red.addFlashAttribute("error", "Invalid fees object.");
        }
    }

    public void update(Long id, Fees entity, RedirectAttributes redirectAttributes, Long id2) {
        Fees existing = findById(id);
        if (existing != null) {
            existing.setName(entity.getName());
            existing.setAmount(entity.getAmount());
            existing.setDescription(entity.getDescription());
            feesRepository.save(existing);
            auditService.record(id2, "UPDATE_DISCIPLINARY", "SUCCESS", "Updated Fees : " + existing.getName());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Fees instance updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Fees instance not found.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Fees existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            feesRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_fees", "SUCCESS", "activate fees " + existing.getName());
                red.addFlashAttribute(
                        "message",
                        "Fees instance activated successfully.");
            } else {
                auditService.record(branch, "deactivate_fees", "SUCCESS",
                        "activate fees " + existing.getName());
                red.addFlashAttribute(
                        "message",
                        "Fees instance deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Disciplinary instance not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long id2) {
        Fees existing = findById(id);
        if (existing != null) {
            feesRepository.deleteById(id);
            auditService.record(id2, "DELETE_FEES", "SUCCESS", "Deleted Fees id = " + id);

            red.addFlashAttribute(
                    "message",
                    "Fees deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "Fees instance not found.");
        }
        feesRepository.deleteById(id);
    }
}
