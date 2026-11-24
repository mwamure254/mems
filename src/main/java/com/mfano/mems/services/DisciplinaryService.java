package com.mfano.mems.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.models.Disciplinary;
import com.mfano.mems.repositories.DisciplinaryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DisciplinaryService {
    private final DisciplinaryRepository disciplinaryRepository;
    private final AuditService auditService;

    public List<Disciplinary> findAll() {
        return disciplinaryRepository.findAll();
    }

    public List<Disciplinary> active(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.isActive() == true)
                .toList();
    }

    public List<Disciplinary> findAllByKey(String key) {
        return disciplinaryRepository.findByReferenceContaining(key);
    }

    public List<Disciplinary> findByBranch(Long b) {
        return disciplinaryRepository.findByBranch(b);
    }

    public Disciplinary findById(Long id) {
        return disciplinaryRepository.findById(id).orElse(null);
    }

    public void save(Long branch, Disciplinary entity, RedirectAttributes red) {
        if (entity != null) {
            entity.setActive(true);
            auditService.record(branch, "CREATE_DISCIPLINARY", "SUCCESS", "Created disciplinary: " + entity.getName());
            disciplinaryRepository.save(entity);
            red.addFlashAttribute("message", "Disciplinary created successfully!");
        } else {
            red.addFlashAttribute("error", "Invalid disciplinary object.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Disciplinary existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            disciplinaryRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_staff", "SUCCESS", "activate disciplinary " + existing.getName());
                red.addFlashAttribute(
                        "message",
                        "Disciplinary instance activated successfully.");
            } else {
                auditService.record(branch, "deactivate_disciplinary", "SUCCESS",
                        "activate disciplinary " + existing.getName());
                red.addFlashAttribute(
                        "message",
                        "Disciplinary instance deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Disciplinary instance not found.");
        }
    }

    public List<Disciplinary> findByBranchAndActive(Long id) {
        return disciplinaryRepository.findByBranchAndActive(id, true);
    }

	public void update(Long id, Disciplinary cat, RedirectAttributes redirectAttributes, Long id2) {
		Disciplinary existing = findById(id);
        if (existing != null) {
            existing.setName(cat.getName());
            existing.setPenalty(cat.getPenalty());
            existing.setDescription(cat.getDescription());
            disciplinaryRepository.save(existing);
            auditService.record(id2, "UPDATE_DISCIPLINARY", "SUCCESS", "Updated disciplinary : " + existing.getName());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Disciplinary instance updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Disciplinary instance not found.");
        }
	}

    public void delete(Long id, RedirectAttributes red, Long id2) {
        Disciplinary existing = findById(id);
        if (existing != null) {
            disciplinaryRepository.deleteById(id);
            auditService.record(id2, "DELETE_DISCIPLINARY", "SUCCESS", "Deleted disciplinary id =" + id);

            red.addFlashAttribute(
                    "message",
                    "Disciplinary deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "Disciplinary instance not found.");
        }
        disciplinaryRepository.deleteById(id);
    }

    public List<Disciplinary> getRecent(Long id) {
        return disciplinaryRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .filter(entry -> entry.getBranch() == id)
                .toList();
    }

    public List<Disciplinary> getStudentFilter(Long id, String filter) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;

        // use equalsIgnoreCase so "day", "Day", "DAY" all work
        if ("day".equalsIgnoreCase(filter)) {
            start = today.atStartOfDay();
            end = today.plusDays(1).atStartOfDay();
        } else if ("month".equalsIgnoreCase(filter)) {
            LocalDate firstOfMonth = today.withDayOfMonth(1);
            start = firstOfMonth.atStartOfDay();
            end = firstOfMonth.plusMonths(1).atStartOfDay();
        } else if ("year".equalsIgnoreCase(filter)) {
            LocalDate firstOfYear = today.withDayOfYear(1);
            start = firstOfYear.atStartOfDay();
            end = firstOfYear.plusYears(1).atStartOfDay();
        } else {
            return disciplinaryRepository.findByBranchOrderByCreatedAtDesc(id); // fallback to all
        }

        return disciplinaryRepository.findBetween(start, end, id);
    }
}
