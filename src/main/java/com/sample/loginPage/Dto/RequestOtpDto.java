package com.sample.loginPage.Dto;

import com.sample.loginPage.model.IdentifierType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestOtpDto {
    private String identifier;
    private IdentifierType type;
}
