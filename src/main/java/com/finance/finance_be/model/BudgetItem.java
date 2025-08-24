package com.finance.finance_be.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;


@Entity
@Table(name="budget_item",
        uniqueConstraints = @UniqueConstraint(name="uk_item_plan_category", columnNames = {"plan_id","category_id"}))
@Data
public class BudgetItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch = FetchType.LAZY)
    @JoinColumn(name="plan_id", nullable=false, foreignKey = @ForeignKey(name="fk_item_plan"))
    private BudgetPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(name="category_id", nullable=false, length=64)
    private BudgetCategory category;

    @Column(name="amount_planned", nullable=false, precision=14, scale=2)
    private BigDecimal amountPlanned;

    @Column(name="note", length=255)
    private String note;
}
