package com.collateralflow.portfolio;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PortfolioRepository extends JpaRepository<Portfolio, UUID> {

    List<Portfolio> findAllByOrderByName();
}
