package com.mfano.mems.dtos;

import java.math.BigDecimal;

import com.mfano.mems.auth.models.Term;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Term term;
    private String description;
    private String type;
    private String paymentMethod; 
    private String transactionReference;
    private BigDecimal amount;
    private  Long student;
}
