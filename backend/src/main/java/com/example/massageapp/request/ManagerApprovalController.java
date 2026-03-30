package com.example.massageapp.request;

import com.example.massageapp.request.dto.ApprovalDecisionDto;
import com.example.massageapp.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manager")
public class ManagerApprovalController {
    private final ManagerApprovalService managerApprovalService;

    public ManagerApprovalController(ManagerApprovalService managerApprovalService) {
        this.managerApprovalService = managerApprovalService;
    }

    @PostMapping("/reassignments/{id}/review")
    public ReassignmentRequest reviewReassignment(@AuthenticationPrincipal AppUserPrincipal principal,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody ApprovalDecisionDto dto) {
        return managerApprovalService.reviewReassignment(principal, id, dto);
    }

    @PostMapping("/block-times/{id}/review")
    public TherapistBlockRequest reviewBlock(@AuthenticationPrincipal AppUserPrincipal principal,
                                             @PathVariable Long id,
                                             @Valid @RequestBody ApprovalDecisionDto dto) {
        return managerApprovalService.reviewBlockRequest(principal, id, dto);
    }
}
