package gov.mgnrega.mis.dto;

import gov.mgnrega.mis.model.GrievanceStatus;
import gov.mgnrega.mis.model.Priority;
import lombok.Data;

@Data
public class GrievanceUpdateRequest {
    private GrievanceStatus status;
    private Priority priority;
    private String assignedTo;
    private String assignedOfficerName;
    private String remarks;
    private String resolutionDetails;
    private boolean escalate;
}
