package com.masaratx.usermanagement.entity;

import com.masaratx.infrastructure.softdelete.entity.SoftDeletable;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "privileges", indexes = {
    @Index(name = "idx_privilege_code", columnList = "code"),
    @Index(name = "idx_privilege_resource", columnList = "resource"),
    @Index(name = "idx_privilege_deleted", columnList = "deleted")
})
@SQLDelete(sql = "UPDATE privileges SET deleted_at = CURRENT_TIMESTAMP, deleted = true WHERE id = ?")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Privilege extends SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String code; // Unique code (e.g., "USER_CREATE", "WORKFLOW_APPROVE")

    @Column(nullable = false, length = 255)
    private String name; // Display name (e.g., "Create User", "Approve Workflow")

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 100)
    private String resource; // Resource type (e.g., "USER", "WORKFLOW", "REPORT")

    @Column(nullable = false, length = 50)
    private String action; // Action type (e.g., "CREATE", "READ", "UPDATE", "DELETE", "APPROVE")

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

