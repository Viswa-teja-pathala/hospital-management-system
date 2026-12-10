package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.DepartmentResponseDto;

import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Department;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.DepartmentRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.DepartmentServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class DepartmentServiceImplementationTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentServiceImplementation departmentService;

    private Department sampleDepartment;
    private Doctor sampleDoctor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleDoctor = Doctor.builder()
                .id(101L)
                .name("Dr. A. Kumar")
                .role("Consultant")
                .build();

        sampleDepartment = new Department();
        sampleDepartment.setId(10L);
        sampleDepartment.setName("Cardiology");
        sampleDepartment.setDoctors(List.of(sampleDoctor));
    }

    @Test
    void testCreateDepartment() {
        when(departmentRepository.save(any(Department.class))).thenReturn(sampleDepartment);

        DepartmentResponseDto response = departmentService.createDepartment(sampleDepartment);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("Cardiology", response.name());
        assertEquals(List.of(101L), response.doctorIds());
    }

    @Test
    void testGetDepartmentById() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));

        DepartmentResponseDto response = departmentService.getDepartmentById(10L);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("Cardiology", response.name());
    }

    @Test
    void testGetDepartmentById_NotFound() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> departmentService.getDepartmentById(999L));
    }

    @Test
    void testUpdateDepartment() {
        Department updatedDetails = new Department();
        updatedDetails.setName("Neurology");

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));
        when(departmentRepository.save(any(Department.class))).thenReturn(sampleDepartment);

        DepartmentResponseDto response = departmentService.updateDepartment(10L, updatedDetails);

        assertNotNull(response);
        assertEquals("Neurology", sampleDepartment.getName());
    }

    @Test
    void testUpdateDepartment_NotFound() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> departmentService.updateDepartment(10L, sampleDepartment));
    }

    @Test
    void testGetAllDepartments() {
        when(departmentRepository.findAll()).thenReturn(List.of(sampleDepartment));

        List<DepartmentResponseDto> departments = departmentService.getAllDepartments();

        assertEquals(1, departments.size());
        assertEquals("Cardiology", departments.get(0).name());
    }

    @Test
    void testGetDoctorsInDepartment() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));

        List<DoctorResponseDto> doctors = departmentService.getDoctorsInDepartment(10L);

        assertEquals(1, doctors.size());
        DoctorResponseDto dto = doctors.get(0);
        assertEquals(101L, dto.id());
        assertEquals("Dr. A. Kumar", dto.name());
        assertEquals(10L, dto.departmentId());
    }

    @Test
    void testGetDoctorsInDepartment_NotFound() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> departmentService.getDoctorsInDepartment(999L));
    }
}