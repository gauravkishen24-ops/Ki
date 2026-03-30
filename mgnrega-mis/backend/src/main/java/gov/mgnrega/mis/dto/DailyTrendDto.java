package gov.mgnrega.mis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyTrendDto {
    private String date;
    private long submitted;
    private long resolved;
}
