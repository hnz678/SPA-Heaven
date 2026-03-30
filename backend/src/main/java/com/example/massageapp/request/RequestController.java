package com.example.massageapp.request;

import com.example.massageapp.request.dto.BlockTimeRequestDto;
import com.example.massageapp.request.dto.ReassignmentRequestDto;
import com.example.massageapp.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping("/reassignments")
    public ReassignmentRequest createReassignment(@AuthenticationPrincipal AppUserPrincipal principal,
                                                  @Valid @RequestBody ReassignmentRequestDto dto) {
        return requestService.submitReassignment(principal, dto);
    }

    @GetMapping("/reassignments")
    public List<ReassignmentRequest> listReassignments() {
        return requestService.listReassignmentRequests();
    }

    @PostMapping("/block-times")
    public TherapistBlockRequest createBlock(@AuthenticationPrincipal AppUserPrincipal principal,
                                             @Valid @RequestBody BlockTimeRequestDto dto) {
        return requestService.submitBlockRequest(principal, dto);
    }

    @GetMapping("/block-times")
    public List<TherapistBlockRequest> listBlocks(@AuthenticationPrincipal AppUserPrincipal principal) {
        return requestService.listBlockRequests(principal);
    }
}
