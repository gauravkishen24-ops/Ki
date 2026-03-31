package gov.mgnrega.mis.controller;

import gov.mgnrega.mis.dto.WorkerSummaryDto;
import gov.mgnrega.mis.model.Worker;
import gov.mgnrega.mis.repository.WorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WorkerController {

    private final WorkerRepository workerRepository;

    @GetMapping
    public ResponseEntity<List<WorkerSummaryDto>> getWorkers(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district) {
        List<Worker> workers;
        if (state != null && district != null) {
            workers = workerRepository.findByStateAndDistrict(state, district);
        } else if (state != null) {
            workers = workerRepository.findByState(state);
        } else {
            workers = workerRepository.findAll();
        }
        List<WorkerSummaryDto> result = workers.stream().map(w -> WorkerSummaryDto.builder()
                .id(w.getId())
                .jobCardNumber(w.getJobCardNumber())
                .name(w.getName())
                .gender(w.getGender())
                .category(w.getCategory())
                .state(w.getState())
                .district(w.getDistrict())
                .block(w.getBlock())
                .gramPanchayat(w.getGramPanchayat())
                .village(w.getVillage())
                .phone(w.getPhone())
                .bankName(w.getBankName())
                .totalDaysWorked(w.getTotalDaysWorked())
                .totalWagesEarned(w.getTotalWagesEarned())
                .active(w.getActive())
                .registrationDate(w.getRegistrationDate())
                .build()).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
