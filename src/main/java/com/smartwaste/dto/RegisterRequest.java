package com.smartwaste.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Size(min = 3, max = 20) public String username;
    @NotBlank @Size(min = 6)           public String password;
    public String email;
    public String fullName;
    public String phone;
}
