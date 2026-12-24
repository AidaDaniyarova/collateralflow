package com.collateralflow.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "portfolio")
public class Portfolio {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "reporting_currency", nullable = false)
    private String reportingCurrency;

    protected Portfolio() {
        // required by JPA
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getReportingCurrency() {
        return reportingCurrency;
    }
}
