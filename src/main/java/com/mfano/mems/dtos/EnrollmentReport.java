package com.mfano.mems.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentReport {
        private String gradeName;
        private Long maleCount;
        private Long femaleCount;
        private Long totalCount;
}
