package gov.mgnrega.mis.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}
