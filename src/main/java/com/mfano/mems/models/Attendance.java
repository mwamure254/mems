package com.mfano.mems.models;

import java.time.LocalDate;
import java.time.LocalTime;

import com.mfano.mems.auth.models.BaseObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "attendance")
@Setter
@Getter
public class Attendance extends BaseObject{
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "staff_id")
    private Staff staff;
    
    private LocalDate date;
    private LocalTime timeIn;
    private LocalTime timeOut;

    @Column(name = "branch_id")
    private Long branch;
}
