package com.finance.finance_be.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "budget_plan",
        uniqueConstraints = @UniqueConstraint(name = "uk_budget_plan_user_month", columnNames = {"user_id","year_month"}))
@Data
public class BudgetPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id", nullable=false)
    private Long userId;

    // format "YYYY-MM"
    @Column(name="year_month", nullable=false, length=7, columnDefinition = "char(7)")
    private String yearMonth;

    @Column(name="locked", nullable=false)
    private boolean locked = false;

    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt = Instant.now();

    @Column(name="updated_at", nullable=false)
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BudgetItem> items = new ArrayList<>();

    @PreUpdate
    public void touch() { this.updatedAt = Instant.now(); }

}
