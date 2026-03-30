package gov.mgnrega.mis.controller;

import gov.mgnrega.mis.dto.GrievanceSummaryDto;
import gov.mgnrega.mis.dto.GrievanceSubmitRequest;
import gov.mgnrega.mis.dto.GrievanceUpdateRequest;
import gov.mgnrega.mis.model.Grievance;
import gov.mgnrega.mis.model.GrievanceActivity;
import gov.mgnrega.mis.service.GrievanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/grievances")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GrievanceController {

    private final GrievanceService grievanceService;

    @PostMapping("/submit")
    public ResponseEntity<?> submit(@Valid @RequestBody GrievanceSubmitRequest request) {
        try {
            Grievance grievance = grievanceService.submitGrievance(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "grievanceNumber", grievance.getGrievanceNumber(),
                    "message", "Grievance submitted successfully. Your grievance number is: " + grievance.getGrievanceNumber()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/track/{grievanceNumber}")
    public ResponseEntity<?> track(@PathVariable String grievanceNumber) {
        return grievanceService.findByGrievanceNumber(grievanceNumber)
                .map(g -> {
                    List<GrievanceActivity> activities = grievanceService.getActivities(g.getId());
                    return ResponseEntity.ok(Map.of(
                            "grievance", grievanceService.toSummaryDto(g),
                            "activities", activities.stream().map(a -> Map.of(
                                    "action", a.getAction(),
                                    "performedBy", a.getPerformedBy(),
                                    "performedByRole", a.getPerformedByRole(),
                                    "notes", a.getNotes() != null ? a.getNotes() : "",
                                    "fromStatus", a.getFromStatus() != null ? a.getFromStatus().name() : "",
                                    "toStatus", a.getToStatus() != null ? a.getToStatus().name() : "",
                                    "performedAt", a.getPerformedAt().toString()
                            )).collect(Collectors.toList())
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<GrievanceSummaryDto>> getAll() {
        List<GrievanceSummaryDto> list = grievanceService.findAll().stream()
                .map(grievanceService::toSummaryDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of()); // placeholder
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody GrievanceUpdateRequest request,
                                    Authentication auth) {
        try {
            String username = auth.getName();
            String role = auth.getAuthorities().iterator().next().getAuthority();
            Grievance updated = grievanceService.updateGrievance(id, request, username, role);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "grievanceNumber", updated.getGrievanceNumber(),
                    "status", updated.getStatus().name()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/activities")
    public ResponseEntity<List<?>> getActivities(@PathVariable Long id) {
        List<GrievanceActivity> activities = grievanceService.getActivities(id);
        List<?> result = activities.stream().map(a -> Map.of(
                "action", a.getAction(),
                "performedBy", a.getPerformedBy(),
                "performedByRole", a.getPerformedByRole(),
                "notes", a.getNotes() != null ? a.getNotes() : "",
                "fromStatus", a.getFromStatus() != null ? a.getFromStatus().name() : "",
                "toStatus", a.getToStatus() != null ? a.getToStatus().name() : "",
                "performedAt", a.getPerformedAt().toString()
        )).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
