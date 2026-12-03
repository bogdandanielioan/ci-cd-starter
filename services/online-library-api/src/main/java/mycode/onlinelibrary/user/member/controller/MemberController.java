package mycode.onlinelibrary.user.member.controller;

import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.user.member.dtos.MemberCreateRequest;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;
import mycode.onlinelibrary.user.member.dtos.MemberUpdateRequest;
import mycode.onlinelibrary.user.member.service.command.MemberCommandService;
import mycode.onlinelibrary.user.member.service.query.MemberQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/members")
@Tag(name = "Members", description = "Member management endpoints. Read operations require member:read. Write operations require member:write.")
public class MemberController {

    private final MemberCommandService memberCommandService;
    private final MemberQueryService memberQueryService;

    public MemberController(
            MemberCommandService memberCommandService,
            MemberQueryService memberQueryService
    ) {
        this.memberCommandService = memberCommandService;
        this.memberQueryService = memberQueryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create member", description = "Required permission: member:write", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse createMember(@Valid @RequestBody MemberCreateRequest request) {
        return memberCommandService.createMember(request);
    }

    @GetMapping
    @Operation(summary = "Get all members", description = "Required permission: member:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<MemberResponse> getAllMembers() {
        return memberQueryService.getAllMembers();
    }

    @GetMapping("/{memberId}")
    @Operation(summary = "Get member by id", description = "Required permission: member:read", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse getMemberById(@PathVariable @Positive Long memberId) {
        return memberQueryService.getMemberById(memberId);
    }

    @GetMapping("/find-by-email")
    @Operation(summary = "Find member by email", description = "Required permission: member:read", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse findByEmail(@RequestParam @NotBlank String email) {
        return memberQueryService.findByEmail(email);
    }

    @GetMapping("/search")
    @Operation(summary = "Search members", description = "Required permission: member:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<MemberResponse> searchMembers(@RequestParam(name = "q", required = false) String query) {
        return memberQueryService.searchMembers(query);
    }

    @GetMapping("/{memberId}/loans")
    @Operation(summary = "Get loans for member", description = "Required permission: member:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LoanResponse> getLoansForMember(@PathVariable @Positive Long memberId) {
        return memberQueryService.getLoansForMember(memberId);
    }

    @PutMapping("/{memberId}")
    @Operation(summary = "Update member", description = "Required permission: member:write", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse updateMember(
            @PathVariable @Positive Long memberId,
            @RequestBody MemberUpdateRequest request
    ) {
        return memberCommandService.updateMember(memberId, request);
    }

    @PatchMapping("/{memberId}")
    @Operation(summary = "Patch member", description = "Required permission: member:write", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse patchMember(
            @PathVariable @Positive Long memberId,
            @RequestBody MemberUpdateRequest request
    ) {
        return memberCommandService.updateMember(memberId, request);
    }

    @DeleteMapping("/{memberId}")
    @Operation(summary = "Delete member", description = "Required permission: member:write", security = @SecurityRequirement(name = "bearerAuth"))
    public MemberResponse deleteMember(@PathVariable @Positive Long memberId) {
        return memberCommandService.deleteMember(memberId);
    }
}
