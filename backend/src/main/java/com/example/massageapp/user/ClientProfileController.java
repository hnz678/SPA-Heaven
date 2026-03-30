package com.example.massageapp.user;

import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.user.dto.ClientProfileResponse;
import com.example.massageapp.user.dto.ClientProfileUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/client/profile")
@PreAuthorize("hasRole('CLIENT')")
public class ClientProfileController {
    private final ClientProfileService clientProfileService;

    public ClientProfileController(ClientProfileService clientProfileService) {
        this.clientProfileService = clientProfileService;
    }

    @GetMapping
    public ClientProfileResponse getProfile(@AuthenticationPrincipal AppUserPrincipal principal) {
        return clientProfileService.getProfile(principal);
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ClientProfileResponse updateProfile(@AuthenticationPrincipal AppUserPrincipal principal,
                                               @Valid @ModelAttribute ClientProfileUpdateRequest request) {
        return clientProfileService.updateProfile(principal, request);
    }

    @GetMapping("/photo")
    public ResponseEntity<byte[]> getPhoto(@AuthenticationPrincipal AppUserPrincipal principal) {
        ClientProfileService.StoredClientPhoto photo = clientProfileService.getPhoto(principal);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=client-photo.jpg")
                .body(photo.data());
    }
}
