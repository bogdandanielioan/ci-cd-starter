package mycode.onlinelibrary.loan.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.service.command.LoanCommandService;
import mycode.onlinelibrary.loan.service.query.LoanQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/loans")
@Tag(name = "Loans", description = "Loan management endpoints. Read operations require loan:read. Write operations require loan:write.")
public class LoanController {

    private final LoanCommandService loanCommandService;
    private final LoanQueryService loanQueryService;

    public LoanController(LoanCommandService loanCommandService, LoanQueryService loanQueryService) {
        this.loanCommandService = loanCommandService;
        this.loanQueryService = loanQueryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create loan", description = "Required permission: loan:write. Decreases the available copies of the book; returns 409 when none are left.", security = @SecurityRequirement(name = "bearerAuth"))
    public LoanResponse createLoan(@Valid @RequestBody LoanCreateRequest request) {
        return loanCommandService.createLoan(request);
    }

    @GetMapping
    @Operation(summary = "Get all loans", description = "Required permission: loan:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LoanResponse> getAllLoans() {
        return loanQueryService.getAllLoans();
    }

    @GetMapping("/{loanId}")
    @Operation(summary = "Get loan by id", description = "Required permission: loan:read", security = @SecurityRequirement(name = "bearerAuth"))
    public LoanResponse getLoanById(@PathVariable @Positive Long loanId) {
        return loanQueryService.getLoanById(loanId);
    }

    @GetMapping("/find-by-member")
    @Operation(summary = "Find loans by member", description = "Required permission: loan:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LoanResponse> findByMember(@RequestParam @Positive Long memberId) {
        return loanQueryService.findByMemberId(memberId);
    }

    @GetMapping("/find-by-book")
    @Operation(summary = "Find loans by book", description = "Required permission: loan:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LoanResponse> findByBook(@RequestParam @Positive Long bookId) {
        return loanQueryService.findByBookId(bookId);
    }

    @GetMapping("/search")
    @Operation(summary = "Search loans", description = "Required permission: loan:read. Filters are optional; active=true keeps only loans not returned yet.", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LoanResponse> searchLoans(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Boolean active
    ) {
        return loanQueryService.searchLoans(memberId, bookId, active);
    }

    @PutMapping("/{loanId}/return")
    @Operation(summary = "Return loan", description = "Required permission: loan:write. Increases the available copies of the book; returns 409 when the loan was already returned.", security = @SecurityRequirement(name = "bearerAuth"))
    public LoanResponse returnLoan(@PathVariable @Positive Long loanId) {
        return loanCommandService.returnLoan(loanId);
    }

    @PatchMapping("/{loanId}/return")
    @Operation(summary = "Patch loan as returned", description = "Required permission: loan:write", security = @SecurityRequirement(name = "bearerAuth"))
    public LoanResponse patchReturnLoan(@PathVariable @Positive Long loanId) {
        return loanCommandService.returnLoan(loanId);
    }
}
