package gov.mgnrega.mis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DistrictStatsDto {
    private String district;
    private long total;
    private long pending;
    private long resolved;
    private long escalated;
}
