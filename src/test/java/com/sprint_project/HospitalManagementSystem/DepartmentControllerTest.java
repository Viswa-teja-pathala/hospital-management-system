package com.sprint_project.HospitalManagementSystem;

import com.sprint_project.HospitalManagementSystem.controller.DepartmentController;
import com.sprint_project.HospitalManagementSystem.dto.DepartmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Department;
import com.sprint_project.HospitalManagementSystem.service.DepartmentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DepartmentControllerTest {

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private DepartmentController departmentController;

    private Department sampleDepartment;
    private DepartmentResponseDto sampleDto;
    private DoctorResponseDto sampleDoctorDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleDepartment = new Department();
        sampleDepartment.setId(1L);
        sampleDepartment.setName("Cardiology");

        sampleDto = new DepartmentResponseDto(
                1L,
                "Cardiology",
                List.of(101L, 102L)
        );

        sampleDoctorDto = new DoctorResponseDto(
                101L,
                "Dr. A. Kumar",
                "Cardiology",
                1L
        );
    }

    @Test
    void testCreateDepartment() {
        when(departmentService.createDepartment(any(Department.class))).thenReturn(sampleDto);

        ResponseEntity<DepartmentResponseDto> response = departmentController.createDepartment(sampleDepartment);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Cardiology", response.getBody().name());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void testUpdateDepartment() {
        when(departmentService.updateDepartment(eq(1L), any(Department.class))).thenReturn(sampleDto);

        ResponseEntity<DepartmentResponseDto> response = departmentController.updateDepartment(1L, sampleDepartment);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(List.of(101L, 102L), response.getBody().doctorIds());
    }

    @Test
    void testGetDepartmentById() {
        when(departmentService.getDepartmentById(1L)).thenReturn(sampleDto);

        ResponseEntity<DepartmentResponseDto> response = departmentController.getDepartmentById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Cardiology", response.getBody().name());
    }

    @Test
    void testGetAllDepartments() {
        when(departmentService.getAllDepartments()).thenReturn(List.of(sampleDto));

        ResponseEntity<List<DepartmentResponseDto>> response = departmentController.getAllDepartments();

        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getBody().isEmpty());
        assertEquals("Cardiology", response.getBody().get(0).name());
    }

    @Test
    void testGetDoctorsInDepartment() {
        when(departmentService.getDoctorsInDepartment(1L)).thenReturn(List.of(sampleDoctorDto));

        ResponseEntity<List<DoctorResponseDto>> response = departmentController.getDoctorsInDepartment(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Dr. A. Kumar", response.getBody().get(0).name());
        assertEquals(101L, response.getBody().get(0).id());
    }
}