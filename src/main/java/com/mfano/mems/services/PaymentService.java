package com.mfano.mems.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.dtos.PaymentDto;
import com.mfano.mems.models.Payment;
import com.mfano.mems.models.Student;
import com.mfano.mems.repositories.PaymentsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentsRepository paymentRepository;
    private final StudentService studentService;
    private final GradeService gradeservice;
    private final AuditService auditService;

    public BigDecimal getStudentInvoices(Long s) {
        return paymentRepository.sumStudentInvoice(s);
    }

    public BigDecimal getStudentPayments(Long s) {
        return paymentRepository.sumStudentPaid(s);
    }

     public BigDecimal getBranchInvoices(Long b) {
        return paymentRepository.sumBranchInvoice(b);
    }

    public BigDecimal getBranchPayments(Long b) {
        return paymentRepository.sumBranchPaid(b);
    }

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public Payment findByReference(Long branch, Long ref){
        return paymentRepository.findByBranchAndReference(branch, ref);
    }

    public List<Payment> findByBranch(Long branch) {
        return paymentRepository.findByBranch(branch);
    }

    public Payment findById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public List<Payment> findByStudent(Long branch, Long student) {
        return paymentRepository.findByBranchAndStudent(branch, student);
    }

    public List<Payment> findByBranchAndTerm(Long branch, Term term) {
        return paymentRepository.findByBranchAndTerm(branch, term);
    }

    public List<Payment> findByBranchAndNameAndTerm(Long branch, String type, Term term) {
        return paymentRepository.findByBranchAndTypeAndTerm(branch, type, term);
    }

    public void savePayment(Payment payment, Long branch, RedirectAttributes red) {
        if (payment == null) {
            red.addFlashAttribute("error", "Invalid payment information");
        } else {

            red.addFlashAttribute("message", "payment for "
                    + studentService.findByReference(payment.getStudent()).getFirstName() + " recorded successfully.");

            paymentRepository.save(payment);
        }
    }

    public void billMultiple(PaymentDto payment, Long branch, RedirectAttributes red, Long grade) {
        if (payment == null) {
            red.addFlashAttribute("error", "Invalid payment information");
        } else {
            for (Student s : studentService.findByGradeActive(branch, grade)) {
                Payment p = new Payment();
                if ("DEBIT".equalsIgnoreCase(payment.getType())) {
                    p.setAmountPaid(payment.getAmount());
                } else if ("CREDIT".equalsIgnoreCase(payment.getType())) {
                    p.setInvoiceAmount(payment.getAmount());
                }
                p.setActive(true);
                p.setPaymentMethod("INVOICE");
                p.setStudent(s.getReference());
                p.setType(payment.getType());
                p.setDescription(payment.getDescription());
                p.setBranch(branch);
                p.setTerm(payment.getTerm());
                p.setTransactionReference(payment.getTransactionReference());

                paymentRepository.save(p);
            }

            auditService.record(branch, "Bill_Multiple", "SUCCESS",
                    "Grade " + gradeservice.findById(grade).getName() + " learners billed successfully.");
            red.addFlashAttribute("message",
                    "Students of " + gradeservice.findById(grade).getName() + " billed successfully.");

        }

    }

    public void billSingle(PaymentDto payment, Long branch, RedirectAttributes red) {
        if (payment == null) {

        } else {
            Payment p = new Payment();
            Student s = studentService.findByReference(payment.getStudent());

            if ("DEBIT".equalsIgnoreCase(payment.getType())) {
                p.setAmountPaid(payment.getAmount());
            } else if ("CREDIT".equalsIgnoreCase(payment.getType())) {
                p.setInvoiceAmount(payment.getAmount());
            }
            p.setActive(true);
            p.setPaymentMethod("INVOICE");
            p.setPaymentMethod(payment.getPaymentMethod());
            p.setStudent(payment.getStudent());
            p.setType(payment.getType());
            p.setDescription(payment.getDescription());
            p.setBranch(branch);
            p.setTerm(payment.getTerm());
            p.setTransactionReference(payment.getTransactionReference());

            auditService.record(branch, "Bill_Single", "SUCCESS",
                    "Learner reference " + s.getReference()
                            + " billed successfully.");
            red.addFlashAttribute("message",
                    "Student " + s.getReference()
                            + " billed successfully.");

            paymentRepository.save(p);
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Payment existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            paymentRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "RESOLVE_PAYMENT", "SUCCESS",
                        "resolved payment " + existing.getReference());
                red.addFlashAttribute(
                        "message",
                        "Payment record resolved successfully.");
            } else {
                auditService.record(branch, "DISPUTE_PAYMENT", "SUCCESS",
                        "disputed payment " + existing.getReference());
                red.addFlashAttribute(
                        "message",
                        "Payment dispute recorded successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Payment record not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long branch) {
        Payment existing = findById(id);
        if (existing != null) {
            paymentRepository.deleteById(id);
            auditService.record(branch, "DELETE_PAYMENT", "SUCCESS", "Deleted transaction id = " + id);

            red.addFlashAttribute(
                    "message",
                    "Fees deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "payment record not found.");
        }
        paymentRepository.deleteById(id);
    }

    public List<Payment> getPaymentFilter(Long branch, String filter) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;

        // use equalsIgnoreCase so "day", "Day", "DAY" all work
        if ("day".equalsIgnoreCase(filter)) {
            start = today.atStartOfDay();
            end = today.plusDays(1).atStartOfDay();
            return paymentRepository.findBetween(start, end, branch);
        } else if ("month".equalsIgnoreCase(filter)) {
            LocalDate firstOfMonth = today.withDayOfMonth(1);
            start = firstOfMonth.atStartOfDay();
            end = firstOfMonth.plusMonths(1).atStartOfDay();
            return paymentRepository.findBetween(start, end, branch);
        } else if ("year".equalsIgnoreCase(filter)) {
            LocalDate firstOfYear = today.withDayOfYear(1);
            start = firstOfYear.atStartOfDay();
            end = firstOfYear.plusYears(1).atStartOfDay();
            return paymentRepository.findBetween(start, end, branch);
        } else if ("dispute".equalsIgnoreCase(filter)) {
            return paymentRepository.findByActiveOrderByCreatedAtDesc(false);
        } else if ("resolve".equalsIgnoreCase(filter)) {
            return paymentRepository.findByActiveOrderByCreatedAtDesc(true);
        } else if ("debit".equalsIgnoreCase(filter)) {
            return paymentRepository.findByTypeOrderByCreatedAtDesc("DEBIT");
        } else if ("credit".equalsIgnoreCase(filter)) {
            return paymentRepository.findByTypeOrderByCreatedAtDesc("CREDIT");
        } else {
            return paymentRepository.findByBranchOrderByCreatedAtDesc(branch); // fallback to all
        }

    }
}