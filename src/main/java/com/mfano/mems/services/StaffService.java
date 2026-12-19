package com.mfano.mems.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.models.Staff;
import com.mfano.mems.repositories.StaffRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StaffService {
    private final StaffRepository staffRepository;
    private final AuditService auditService;

    public List<Staff> findAll() {
        return staffRepository.findAll();
    }

    public boolean attendanceLookUp(Staff s, LocalDate ld) {
        return staffRepository.findStaffByCreatedAt(s, ld.atStartOfDay());
    }

    public List<Staff> active(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.isActive() == true)
                .toList();
    }

    public List<Staff> findAllByKey(Long branch, String key) {
        return staffRepository.findByBranch(branch).stream()
                .filter(entry -> entry.getEmail().contains(key) || entry.getFirstName().contains(key)
                        || entry.getLastName().contains(key)
                        || entry.getPhone().contains(key) || entry.getAddress().contains(key))
                .toList();
    }

    public List<Staff> findByBranch(Long b) {
        return staffRepository.findByBranch(b);
    }

    public Staff findById(Long id) {
        return staffRepository.findById(id).orElse(null);
    }

    public Staff findByReference(Long key) {
        return staffRepository.findByReference(key);
    }

    public Staff findByStaffNumber(String key) {
        return staffRepository.findByStaffNumber(key);
    }

    public void save(Long branch, Staff entity, RedirectAttributes red) {
        if (entity == null) {
            red.addFlashAttribute("error", "Invalid staff object.");
        } else if (findByStaffNumber(entity.getStaffNumber()) != null) {
            red.addFlashAttribute("error", "Staff alredy exists by Staff Number.");

        } else {
            staffRepository.save(entity);
            auditService.record(branch, "CREATE_STAFF", "SUCCESS", "Created staff: " + entity.getEmail());
            red.addFlashAttribute("message", "Staff created successfully!");
        }
    }

    public void update(Long id, Staff entity, RedirectAttributes redirectAttributes, Long branch) {
        Staff existing = findById(id);
        if (existing != null) {
            existing.setFirstName(entity.getFirstName());
            existing.setLastName(entity.getLastName());
            existing.setJoinDate(entity.getJoinDate());
            existing.setOtherName(entity.getOtherName());
            existing.setStaffNumber(entity.getStaffNumber());
            existing.setPhone(entity.getPhone());
            existing.setEmail(entity.getEmail());
            existing.setAddress(entity.getAddress());
            existing.setGender(entity.getGender());
            existing.setLocation(entity.getLocation());
            existing.setDob(entity.getDob());

            auditService.record(branch, "UPDATE_STAFF", "SUCCESS", "Updated staff : " + entity.getEmail());
            staffRepository.save(existing);
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Staff updated successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Staff not found.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Staff existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            staffRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "activate_staff", "SUCCESS", "activate staff " + existing.getEmail());
                red.addFlashAttribute(
                        "message",
                        "Staff activated successfully.");
            } else {
                auditService.record(branch, "deactivate_staff", "SUCCESS",
                        "activate staff " + existing.getEmail());
                red.addFlashAttribute(
                        "message",
                        "Staff deactivated successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Staff not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long branch) {
        Staff existing = findById(id);
        if (existing != null) {
            staffRepository.deleteById(id);
            auditService.record(branch, "delete_staff", "SUCCESS", "Deleted Staff id = " + id);

            red.addFlashAttribute(
                    "message",
                    "Staff deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "Staff not found.");
        }
    }

    public List<Staff> findStaffFilter(Long branch, String filter) {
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
            return staffRepository.findByBranchOrderByCreatedAtDesc(branch); // fallback to all
        }

        return staffRepository.findBetween(start, end, branch);
    }

    public int countByBranchAndActive1(Long id) {
        return staffRepository.countByBranchAndActiveAndJobType(id, true, "TEACHING");
    }

    public int countByBranchAndActive2(Long id) {
        return staffRepository.countByBranchAndActiveAndJobType(id, true, "SUPPORT");
    }

    public List<Staff> findByBranchAndActive(Long id) {
        return staffRepository.findByBranchAndActive(id, true);
    }

}
