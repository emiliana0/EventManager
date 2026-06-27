package bg.sofia.uni.event_management.controller;

import bg.sofia.uni.event_management.dto.PresentationMaterialRequest;
import bg.sofia.uni.event_management.dto.PresentationMaterialResponse;
import bg.sofia.uni.event_management.security.SecurityUtil;
import bg.sofia.uni.event_management.service.PresentationMaterialService;
import bg.sofia.uni.event_management.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PresentationMaterialController {

    private final PresentationMaterialService materialService;
    private final UserService userService;

    public PresentationMaterialController(PresentationMaterialService materialService,
                                          UserService userService) {
        this.materialService = materialService;
        this.userService = userService;
    }

    // ===================== GET BY SPEAKER =====================

    @GetMapping("/speakers/{speakerId}/materials")
    @Operation(summary = "Get speaker's materials")
    public List<PresentationMaterialResponse> getBySpeaker(@PathVariable Long speakerId) {
        return materialService.getBySpeaker(speakerId);
    }

    // ===================== GET BY ID =====================

    @GetMapping("/materials/{id}")
    @Operation(summary = "Get material by id")
    public PresentationMaterialResponse getById(@PathVariable Long id) {
        return materialService.getById(id);
    }

    // ===================== UPLOAD =====================

    @PostMapping("/speakers/{speakerId}/materials")
    @Operation(summary = "Upload material")
    public ResponseEntity<PresentationMaterialResponse> upload(
        @PathVariable Long speakerId,
        @RequestBody @Valid PresentationMaterialRequest request
    ) {
        Long currentUserId = userService
            .getByEmail(SecurityUtil.getCurrentEmail())
            .id();

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(materialService.upload(currentUserId, speakerId, request));
    }

    // ===================== DELETE =====================

    @DeleteMapping("/materials/{id}")
    @Operation(summary = "Delete material")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        Long currentUserId = userService
            .getByEmail(SecurityUtil.getCurrentEmail())
            .id();

        materialService.delete(currentUserId, id);

        return ResponseEntity.noContent().build();
    }
}
