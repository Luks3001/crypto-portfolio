package com.lucas.crypto_portfolio.controller;

import com.lucas.crypto_portfolio.dto.request.CreateTransactionRequest;
import com.lucas.crypto_portfolio.dto.request.UpdateTransactionRequest;
import com.lucas.crypto_portfolio.dto.response.TransactionResponse;
import com.lucas.crypto_portfolio.entity.Transaction;
import com.lucas.crypto_portfolio.mapper.TransactionMapper;
import com.lucas.crypto_portfolio.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Validated
@Tag(name = "Transações", description = "Endpoints de compra e venda para o usuário autenticado")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;

    @PostMapping
    @Operation(summary = "Criar transação para o usuário autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transação criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Ativo ou usuário não encontrado")
    })
    public ResponseEntity<TransactionResponse> createTransaction(
            @Parameter(description = "Identificador do ativo", example = "1")
            @RequestParam @Positive(message = "O assetId deve ser maior que zero") Long assetId,
            Authentication authentication,
            @Valid @RequestBody CreateTransactionRequest request
    ) {
        String userEmail = authentication.getName();
        Transaction transaction = transactionMapper.toEntity(request);
        Transaction createdTransaction = transactionService.createTransaction(userEmail, assetId, transaction);
        TransactionResponse response = transactionMapper.toResponse(createdTransaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar transação do usuário autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transação atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Transação, ativo ou usuário não encontrado")
    })
    public ResponseEntity<TransactionResponse> updateTransaction(
            @PathVariable("id") @Positive(message = "O id deve ser maior que zero") Long id,
            Authentication authentication,
            @Valid @RequestBody UpdateTransactionRequest request
    ) {
        String userEmail = authentication.getName();
        Transaction updatedTransaction = transactionService.updateTransaction(userEmail, id, request);
        TransactionResponse response = transactionMapper.toResponse(updatedTransaction);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir transação do usuário autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transação excluída com sucesso"),
            @ApiResponse(responseCode = "400", description = "Operação inválida"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Transação ou usuário não encontrado")
    })
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable("id") @Positive(message = "O id deve ser maior que zero") Long id,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();
        transactionService.deleteTransaction(userEmail, id);
        return ResponseEntity.noContent().build();
    }
}
