package com.lucas.crypto_portfolio.controller;

import com.lucas.crypto_portfolio.dto.request.CreateAssetRequest;
import com.lucas.crypto_portfolio.dto.request.UpdateAssetRequest;
import com.lucas.crypto_portfolio.dto.response.AssetResponse;
import com.lucas.crypto_portfolio.entity.Asset;
import com.lucas.crypto_portfolio.mapper.AssetMapper;
import com.lucas.crypto_portfolio.service.AssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/assets")
@RequiredArgsConstructor
@Validated
@Tag(name = "Ativos", description = "Endpoints de cadastro de ativos")
@SecurityRequirement(name = "bearerAuth")
public class AssetController {

    private final AssetService assetService;
    private final AssetMapper assetMapper;

    @GetMapping
    @Operation(summary = "Listar ativos cadastrados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ativos retornados com sucesso"),
            @ApiResponse(responseCode = "401", description = "NÃ£o autenticado")
    })
    public ResponseEntity<List<AssetResponse>> getAssets() {
        List<AssetResponse> response = assetService.getAllAssets()
                .stream()
                .map(assetMapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo ativo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ativo criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "409", description = "Ativo já cadastrado")
    })
    public ResponseEntity<AssetResponse> createAsset(@Valid @RequestBody CreateAssetRequest request) {
        Asset asset = assetMapper.toEntity(request);
        Asset createdAsset = assetService.createAsset(asset);
        AssetResponse response = assetMapper.toResponse(createdAsset);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar ativo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ativo atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Ativo não encontrado"),
            @ApiResponse(responseCode = "409", description = "Símbolo já cadastrado")
    })
    public ResponseEntity<AssetResponse> updateAsset(
            @PathVariable("id") @Positive(message = "O id deve ser maior que zero") Long id,
            @Valid @RequestBody UpdateAssetRequest request
    ) {
        Asset asset = assetMapper.toEntity(request);
        Asset updatedAsset = assetService.updateAsset(id, asset);
        AssetResponse response = assetMapper.toResponse(updatedAsset);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir ativo")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ativo excluído com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Ativo não encontrado"),
            @ApiResponse(responseCode = "409", description = "Ativo possui transações vinculadas")
    })
    public ResponseEntity<Void> deleteAsset(
            @PathVariable("id") @Positive(message = "O id deve ser maior que zero") Long id
    ) {
        assetService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }
}
