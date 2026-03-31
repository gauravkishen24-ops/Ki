package gov.mgnrega.mis.controller;

import gov.mgnrega.mis.dto.WorkDashboardStatsDto;
import gov.mgnrega.mis.dto.WorkSummaryDto;
import gov.mgnrega.mis.service.WorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/works")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WorkController {

    private final WorkService workService;

    @GetMapping("/dashboard")
    public ResponseEntity<WorkDashboardStatsDto> getWorkDashboard(
            @RequestParam(required = false) String state) {
        return ResponseEntity.ok(workService.getWorkDashboardStats(state));
    }

    @GetMapping
    public ResponseEntity<List<WorkSummaryDto>> getAllWorks(
            @RequestParam(required = false) String state) {
        return ResponseEntity.ok(workService.getAllWorks(state));
    }
}
