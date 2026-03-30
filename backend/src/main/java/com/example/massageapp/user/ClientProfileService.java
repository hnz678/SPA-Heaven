package com.example.massageapp.user;

import com.example.massageapp.common.BusinessRuleException;
import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.user.dto.ClientProfileResponse;
import com.example.massageapp.user.dto.ClientProfileUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class ClientProfileService {
    private final ClientProfileRepository clientProfileRepository;
    private final UserRepository userRepository;
    private final ProfileImageService profileImageService;

    public ClientProfileService(ClientProfileRepository clientProfileRepository,
                                UserRepository userRepository,
                                ProfileImageService profileImageService) {
        this.clientProfileRepository = clientProfileRepository;
        this.userRepository = userRepository;
        this.profileImageService = profileImageService;
    }

    @Transactional(readOnly = true)
    public ClientProfileResponse getProfile(AppUserPrincipal principal) {
        requireClient(principal);
        ClientProfile profile = getOrCreateProfile(principal.id());
        return toResponse(profile);
    }

    @Transactional
    public ClientProfileResponse updateProfile(AppUserPrincipal principal, ClientProfileUpdateRequest request) {
        requireClient(principal);
        ClientProfile profile = getOrCreateProfile(principal.id());
        User user = profile.getUser();

        String email = normalize(request.getEmail());
        if (userRepository.existsByEmailAndIdNot(email, user.getId())) {
            throw new BusinessRuleException("Email already exists");
        }

        boolean hasExistingPhoto = (profile.getPhotoData() != null && profile.getPhotoData().length > 0)
                || StringUtils.hasText(profile.getPhotoUrl());
        boolean hasNewUrl = StringUtils.hasText(request.getPhotoUrl());
        boolean hasNewFile = request.getPhotoFile() != null && !request.getPhotoFile().isEmpty();
        if (!hasExistingPhoto && !hasNewUrl && !hasNewFile) {
            throw new BusinessRuleException("Photo URL or uploaded photo is required");
        }

        user.setFullName(normalize(request.getName()));
        user.setEmail(email);
        profile.setCellphone(normalize(request.getCellphone()));
        profile.setAddress(trimToNull(request.getAddress()));
        profile.setAptNumber(trimToNull(request.getAptNumber()));
        profile.setCity(trimToNull(request.getCity()));
        profile.setState(trimToNull(request.getState()));
        profile.setCountry(trimToNull(request.getCountry()));
        profile.setPreferredTherapistGender(trimToNull(request.getPreferredTherapistGender()));

        if (hasNewFile) {
            ProfileImageService.ProcessedProfileImage processed = profileImageService.process(request.getPhotoFile());
            profile.setPhotoData(processed.bytes());
            profile.setPhotoContentType(processed.contentType());
            profile.setPhotoUrl(null);
            profile.setPhotoUpdatedAt(Instant.now());
        } else if (hasNewUrl) {
            profile.setPhotoUrl(normalize(request.getPhotoUrl()));
            profile.setPhotoData(null);
            profile.setPhotoContentType(null);
            profile.setPhotoUpdatedAt(Instant.now());
        }

        userRepository.save(user);
        clientProfileRepository.save(profile);
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public StoredClientPhoto getPhoto(AppUserPrincipal principal) {
        requireClient(principal);
        ClientProfile profile = getOrCreateProfile(principal.id());
        if (profile.getPhotoData() == null || profile.getPhotoData().length == 0 || !StringUtils.hasText(profile.getPhotoContentType())) {
            throw new ResourceNotFoundException("Profile photo not found");
        }
        return new StoredClientPhoto(profile.getPhotoData(), profile.getPhotoContentType());
    }

    private ClientProfile getOrCreateProfile(Long userId) {
        return clientProfileRepository.findById(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                    ClientProfile profile = new ClientProfile();
                    profile.setUser(user);
                    profile.setClientUuid(UUID.randomUUID().toString());
                    return clientProfileRepository.save(profile);
                });
    }

    private ClientProfileResponse toResponse(ClientProfile profile) {
        String photo = StringUtils.hasText(profile.getPhotoUrl())
                ? profile.getPhotoUrl()
                : hasStoredPhoto(profile) ? buildEmbeddedPhoto(profile) : "";
        return new ClientProfileResponse(
                profile.getClientUuid(),
                photo,
                profile.getUser().getFullName(),
                valueOrEmpty(profile.getCellphone()),
                profile.getUser().getEmail(),
                valueOrEmpty(profile.getAddress()),
                valueOrEmpty(profile.getAptNumber()),
                valueOrEmpty(profile.getCity()),
                valueOrEmpty(profile.getState()),
                valueOrEmpty(profile.getCountry()),
                valueOrEmpty(profile.getPreferredTherapistGender())
        );
    }

    private String buildEmbeddedPhoto(ClientProfile profile) {
        return "data:" + profile.getPhotoContentType() + ";base64," + Base64.getEncoder().encodeToString(profile.getPhotoData());
    }

    private boolean hasStoredPhoto(ClientProfile profile) {
        return profile.getPhotoData() != null && profile.getPhotoData().length > 0;
    }

    private void requireClient(AppUserPrincipal principal) {
        if (principal == null || principal.role() != Role.CLIENT) {
            throw new BusinessRuleException("Client access is required");
        }
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = normalize(value);
        return StringUtils.hasText(trimmed) ? trimmed : null;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public record StoredClientPhoto(byte[] data, String contentType) {
    }
}
