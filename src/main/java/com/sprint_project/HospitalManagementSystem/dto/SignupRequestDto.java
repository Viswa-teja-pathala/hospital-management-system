package com.sprint_project.HospitalManagementSystem.dto;

import com.sprint_project.HospitalManagementSystem.entity.Role;
import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class SignupRequestDto {
    private String username;
    private String password;
    private String email;
    private Role role;
}

