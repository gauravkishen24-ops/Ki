package gov.mgnrega.mis.controller;

import gov.mgnrega.mis.dto.DashboardStatsDto;
import gov.mgnrega.mis.dto.WorkDashboardStatsDto;
import gov.mgnrega.mis.service.DashboardService;
import gov.mgnrega.mis.service.WorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;
    private final WorkService workService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }

    @GetMapping("/work-stats")
    public ResponseEntity<WorkDashboardStatsDto> getWorkStats(
            @RequestParam(required = false) String state) {
        return ResponseEntity.ok(workService.getWorkDashboardStats(state));
    }

    @GetMapping("/combined")
    public ResponseEntity<Map<String, Object>> getCombinedStats(
            @RequestParam(required = false) String state) {
        Map<String, Object> combined = new HashMap<>();
        combined.put("grievances", dashboardService.getStats());
        combined.put("works", workService.getWorkDashboardStats(state));
        return ResponseEntity.ok(combined);
    }
}
