package gov.mgnrega.mis.dto;

import gov.mgnrega.mis.model.GrievanceCategory;
import gov.mgnrega.mis.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GrievanceSubmitRequest {

    @NotBlank
    private String complainantName;
    private String complainantPhone;
    private String complainantEmail;

    @NotBlank
    private String jobCardNumber;

    @NotBlank
    private String state;

    @NotBlank
    private String district;

    @NotBlank
    private String block;

    private String gramPanchayat;

    @NotNull
    private GrievanceCategory category;

    @NotBlank
    private String grievanceType;

    @NotBlank
    private String description;

    private String expectedResolution;
    private Priority priority;
    private String workId;
    private String financialYear;
    private Double amountInvolved;
}
