//package com.masaratx.workflow.entity;
//
//import com.masaratx.infrastructure.tenant.entity.Organization;
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Entity
//@Table(name = "user_account", indexes = {
//    @Index(name = "idx_user_org", columnList = "organization_id")
//})
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class UserAccount {
//
//    @Id
//    private Long id;
//
//    private String username;
//
//    @Enumerated(EnumType.STRING)
//    private UserRole role; // COMPLIANCE, MANAGER, ADMIN
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "organization_id")
//    private Organization organization;
//
//    public enum UserRole {
//        COMPLIANCE, MANAGER, ADMIN, APPROVER, EMPLOYEE
//    }
//}
//
