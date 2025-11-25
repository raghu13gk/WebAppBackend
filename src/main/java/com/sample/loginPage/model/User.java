package com.sample.loginPage.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users",
        uniqueConstraints ={
        @UniqueConstraint(name = "email",columnNames = "email"),
        @UniqueConstraint(name = "phoneNumber",columnNames = "phoneNumber")
})

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String identifier; // phone or email

    private String email;
    private String phone;
    private boolean verified;
}
