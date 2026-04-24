package com.lucas.crypto_portfolio.controller;

import com.lucas.crypto_portfolio.dto.response.PortfolioAssetResponse;
import com.lucas.crypto_portfolio.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/portfolio")
@RequiredArgsConstructor
@Tag(name = "Portfólio", description = "Endpoints de consulta da carteira do usuário autenticado")
@SecurityRequirement(name = "bearerAuth")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/me")
    @Operation(summary = "Consultar portfólio do usuário autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Portfólio retornado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<List<PortfolioAssetResponse>> getMyPortfolio(Authentication authentication) {
        String email = authentication.getName();
        List<PortfolioAssetResponse> portfolio = portfolioService.getUserPortfolioByEmail(email);
        return ResponseEntity.ok(portfolio);
    }
}
