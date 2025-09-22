package ru.em.bcms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;

import java.math.BigDecimal;

@Validated
@RequestMapping("/api/bank-cards")
@Tag(name = "Bank Card service", description = "Operations with bank cards")
public interface BankCardApi {

    @Operation(summary = "Get own bank cards", tags = {"BankCard"}, description = "Returns paginated list of user's own cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cards retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @GetMapping("/own")
    Page<BankCardResponseDto> getOwnCards(HttpServletRequest request,
                                          Pageable pageable,
                                          @RequestParam(required = false) String search);

    @Operation(summary = "Get card by ID", tags = {"BankCard"}, description = "Returns card if it belongs to the user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @GetMapping("/{id}")
    BankCardResponseDto getById(HttpServletRequest request, @PathVariable Long id);

    @Operation(summary = "Request card block", tags = {"BankCard"}, description = "User requests to block their card")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Block request accepted"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PatchMapping("/request-block")
    void requestBlock(HttpServletRequest request, @RequestBody BankCardBlockRequestDto dto);

    @Operation(summary = "Transfer between own cards", tags = {"BankCard"}, description = "Transfers money between user's own cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transfer successful"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "400", description = "Invalid transfer", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PostMapping("/transfer")
    void transfer(HttpServletRequest request, @RequestBody BankCardTransferRequestDto dto);

    @Operation(summary = "Get card balance", tags = {"BankCard"}, description = "Returns balance of user's card")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @GetMapping("/{id}/balance")
    BigDecimal getBalance(HttpServletRequest request, @PathVariable Long id);

    @Operation(summary = "Filter own cards", tags = {"BankCard"}, description = "Returns filtered list of user's cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filtered cards retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid filter", content = @Content(schema = @Schema(implementation = IncorrectData.class))),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PostMapping("/filter")
    Page<BankCardResponseDto> filter(HttpServletRequest request,
                                     @RequestBody BankCardFilterDto filter,
                                     Pageable pageable);

    @Operation(summary = "Create bank card", tags = {"BankCard"}, description = "Creates new bank card")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Card created"),
            @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PostMapping
    BankCardResponseDto create(@RequestBody BankCardRequestDto dto);

    @Operation(summary = "Update bank card", tags = {"BankCard"}, description = "Updates fields of existing card")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card updated"),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PutMapping("/{id}")
    BankCardResponseDto update(@PathVariable Long id, @RequestBody BankCardUpdateDto dto);

    @Operation(summary = "Activate card", tags = {"BankCard"}, description = "Activates card by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card activated"),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PatchMapping("/{id}/activate")
    void activate(@PathVariable Long id);

    @Operation(summary = "Block card", tags = {"BankCard"}, description = "Blocks card by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card blocked"),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @PatchMapping("/{id}/block")
    void block(@PathVariable Long id);

    @Operation(summary = "Delete card", tags = {"BankCard"}, description = "Deletes card by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Card deleted"),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @DeleteMapping("/{id}")
    void delete(@PathVariable Long id);

    @Operation(summary = "Get all cards", tags = {"BankCard"}, description = "Returns paginated list of all cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cards retrieved"),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content(schema = @Schema(implementation = IncorrectData.class)))
    })
    @GetMapping
    Page<BankCardResponseDto> getAll(Pageable pageable);
}



