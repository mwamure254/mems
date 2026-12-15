package com.mfano.mems.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.dtos.EnrollmentReport;
import com.mfano.mems.models.Student;
import com.mfano.mems.repositories.StudentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;
    private final AuditService auditService;

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<Student> findByBranch(Long id) {
        return studentRepository.findByBranch(id);
    }
    
    public Student findByReference(Long student) {
        return studentRepository.findByReference(student);
    }

    public int countByBranchAndActive(Long br) {
        return studentRepository.countByBranchAndActive(br, true);
    }

    public List<Student> findByBranchAndGrade(Long id, Long grade) {
        return studentRepository.findByBranch(id).stream()
                .filter(entry -> entry.getGrade() == grade)
                .toList();
    }

    public List<Student> findByBranchActiveStudent(Long id) {
        return studentRepository.findByBranch(id).stream()
                .filter(entry -> entry.isActive() == true)
                .toList();
    }

    public List<Student> findByGrade(Long id) {
        return studentRepository.findByGrade(id);
    }

    public List<Student> findByGradeActive(Long id, Long grade) {
        return studentRepository.findByBranch(id).stream()
                .filter(entry -> entry.getGrade() == grade && entry.isActive() == true)
                .toList();
    }

    public Integer countByGrade(Long branch, Long grade) {
        return studentRepository.countByBranchAndGrade(branch, grade);
    }

    public List<Student> findByBranchAndActive(Long id) {
        return studentRepository.findByBranchAndActive(id, true);
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public Student findById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public List<EnrollmentReport> getEnrollmentReports(Long branch) {
        return studentRepository.findEnrollmentReport(branch);
    }

    public void save(Long auth, Student entity, RedirectAttributes red) {
        if (entity != null) {
            entity.setAdmissionGrade(entity.getGrade());
            if ("active".equalsIgnoreCase(entity.getStatus())) {
                entity.setActive(true);
            }
            studentRepository.save(entity);
            auditService.record(auth, "CREATE_STUDENT", "SUCCESS", "Created student");
            red.addFlashAttribute("message", "Student saved successfully.");
        } else {
            red.addFlashAttribute("error", "Something went wrong, student could not save.");
        }
    }

    public void toggleActive(Long id, RedirectAttributes redirectAttributes, Long branch) {
        Student existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            studentRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "toggle_role", "SUCCESS",
                        "Activate Student " + existing.getAdmissionNumber());
                redirectAttributes.addFlashAttribute(
                        "message",
                        "Student activated successfully.");
            } else {
                auditService.record(branch, "toggle_student", "SUCCESS",
                        "Deactivate student " + existing.getAdmissionNumber());
                redirectAttributes.addFlashAttribute(
                        "message",
                        "Student deactivated successfully.");
            }
        } else {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Student not found.");
        }
    }

    public void update(Long id, Student entity, RedirectAttributes redirectAttributes, Long branch) {
        Student existing = findById(id);
        if (existing != null) {
            existing.setFirstName(entity.getFirstName());
            existing.setLastName(entity.getLastName());
            existing.setOtherName(entity.getOtherName());
            existing.setDob(entity.getDob());
            existing.setUpload(entity.getUpload());
            existing.setParentName(entity.getParentName());
            existing.setParentPhone(entity.getParentPhone());
            existing.setAdmissionNumber(entity.getAdmissionNumber());
            existing.setGender(entity.getGender());
            existing.setGrade(entity.getGrade());
            existing.setStream(entity.getStream());
            existing.setStatus(entity.getStatus());
            if ("active".equalsIgnoreCase(entity.getStatus())) {
                entity.setActive(true);
            }

            studentRepository.save(existing);
            auditService.record(branch, "UPDATE_STUDENT", "SUCCESS", "Updated student");
            redirectAttributes.addFlashAttribute("message", "Student updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "No student found to update .");
        }
    }

    public void moveAll(Long id, Long entity, RedirectAttributes red, Long auth) {
        List<Student> existing = studentRepository.findByBranchAndActive(auth, true).stream()
                .filter(entry -> entry.getGrade() == id).toList();
        if (existing == null) {
            red.addFlashAttribute("error", "No students found to move, the grade selected has no learners.");
        } else {
            for (Student student : existing) {
                student.setGrade(entity);
                studentRepository.save(student);
                auditService.record(auth, "MOVE_STUDENT", "SUCCESS",
                        "Moved student " + student.getAdmissionNumber() + " to grade id: " + entity);
            }
            red.addFlashAttribute("message", "Students moved successfully.");
        }

    }

    public void move(Long id, Long entity, RedirectAttributes red, Long auth) {
        Student existing = findById(id);
        if (existing != null) {
            existing.setGrade(entity);
            studentRepository.save(existing);
            auditService.record(auth, "MOVE_STUDENT", "SUCCESS", "Moved student to grade id: " + entity);
            red.addFlashAttribute("message", "Student moved successfully.");
        } else {
            red.addFlashAttribute("error", "No student found to move .");
        }
    }

    public void delete(Long auth, Long id, RedirectAttributes red) {
        Student existing = findById(id);
        if (existing != null) {
            studentRepository.delete(existing);
            auditService.record(auth, "DELETE_STUDENT", "SUCCESS", "Deleted student");
            red.addFlashAttribute("message", "Student deleted successfully.");
        } else {
            red.addFlashAttribute("error", "No student found to delete .");
        }
    }

    public void transfer(Long branch, Long student, RedirectAttributes red) {

    }

    public List<Student> getRecent(Long auth) {
        return studentRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .filter(entry -> entry.getBranch() == auth)
                .toList();
    }

    public List<Student> getStudentFilter(Long branch, String filter) {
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
            return studentRepository.findByBranchOrderByCreatedAtDesc(branch); // fallback to all
        }

        return studentRepository.findBetween(start, end, branch);
    }
}