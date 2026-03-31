package gov.mgnrega.mis.websocket;

import gov.mgnrega.mis.service.DashboardService;
import gov.mgnrega.mis.service.WorkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DashboardBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;
    private final DashboardService dashboardService;
    private final WorkService workService;

    @Scheduled(fixedDelay = 30000) // every 30 seconds
    public void broadcastDashboardStats() {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("grievances", dashboardService.getStats());
            payload.put("works", workService.getWorkDashboardStats(null));
            messagingTemplate.convertAndSend("/topic/dashboard", payload);
            log.debug("Dashboard stats broadcast sent");
        } catch (Exception e) {
            log.error("Error broadcasting dashboard stats: {}", e.getMessage());
        }
    }

    @Scheduled(fixedDelay = 60000) // every 60 seconds
    public void broadcastWorkStats() {
        try {
            messagingTemplate.convertAndSend("/topic/works", workService.getWorkDashboardStats(null));
            log.debug("Work stats broadcast sent");
        } catch (Exception e) {
            log.error("Error broadcasting work stats: {}", e.getMessage());
        }
    }
}
