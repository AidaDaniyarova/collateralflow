package com.collateralflow.portfolio;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/portfolios")
class PortfolioController {

    private final PortfolioRepository portfolios;

    PortfolioController(PortfolioRepository portfolios) {
        this.portfolios = portfolios;
    }

    @GetMapping
    List<PortfolioResponse> list() {
        return portfolios.findAllByOrderByName().stream().map(PortfolioResponse::from).toList();
    }
}
