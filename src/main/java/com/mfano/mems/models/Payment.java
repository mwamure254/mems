package com.mfano.mems.models;

import java.math.BigDecimal;

import com.mfano.mems.auth.models.CommonObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "payments")
@Setter
@Getter
public class Payment extends CommonObject{
    @Column(name = "student_id")
    private Long student;
    
    private BigDecimal invoiceAmount; //credit
    private BigDecimal amountPaid; //debit
    //this.name = //credit/debit
    private String paymentMethod; // M-Pesa, Bank, Cash, Airtel Money //Invoice
    private String transactionReference; // M-Pesa code// invoice number

    @Column(name = "branch_id")
    private Long branch;
}
