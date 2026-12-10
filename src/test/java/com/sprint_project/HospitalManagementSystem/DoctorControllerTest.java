package com.sprint_project.HospitalManagementSystem;

import com.sprint_project.HospitalManagementSystem.controller.DoctorController;
import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.service.DoctorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DoctorControllerTest {

    @Mock
    private DoctorService doctorService;

    @InjectMocks
    private DoctorController doctorController;

    private Doctor sampleDoctor;
    private DoctorResponseDto sampleDoctorDto;
    private AppointmentResponseDto sampleAppointmentDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleDoctor = Doctor.builder()
                .id(200L)
                .name("Dr. A. Kumar")
                .specialization("Cardiology")
                .gender("Male")
                .role("Consultant")
                .build();

        sampleDoctorDto = new DoctorResponseDto(
                200L,
                "Dr. A. Kumar",
                "Cardiology",
                10L // departmentId
        );

        sampleAppointmentDto = new AppointmentResponseDto(
                101L,
                100L, // patientId
                200L, // doctorId
                "X-rays Checkup"
        );
    }

    @Test
    void testCreateDoctor() {
        when(doctorService.createDoctor(any(Doctor.class))).thenReturn(sampleDoctorDto);

        ResponseEntity<DoctorResponseDto> response = doctorController.createDoctor(sampleDoctor);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("Dr. A. Kumar", response.getBody().name());
    }

    @Test
    void testGetDoctorById() {
        when(doctorService.getDoctorById(200L)).thenReturn(sampleDoctorDto);

        ResponseEntity<DoctorResponseDto> response = doctorController.getDoctorById(200L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(200L, response.getBody().id());
    }

    @Test
    void testUpdateDoctor() {
        when(doctorService.updateDoctor(eq(200L), any(Doctor.class))).thenReturn(sampleDoctorDto);

        ResponseEntity<DoctorResponseDto> response = doctorController.updateDoctor(200L, sampleDoctor);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Cardiology", response.getBody().specialization());
    }

    @Test
    void testGetAllDoctors() {
        when(doctorService.getAllDoctors()).thenReturn(List.of(sampleDoctorDto));

        ResponseEntity<List<DoctorResponseDto>> response = doctorController.getAllDoctors();

        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getBody().isEmpty());
        assertEquals("Dr. A. Kumar", response.getBody().get(0).name());
    }

    @Test
    void testGetAppointmentsForDoctor() {
        when(doctorService.getAppointmentsForDoctor(200L)).thenReturn(List.of(sampleAppointmentDto));

        ResponseEntity<List<AppointmentResponseDto>> response = doctorController.getAppointmentsForDoctor(200L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(101L, response.getBody().get(0).id());
        assertEquals(100L, response.getBody().get(0).patientId());
        assertEquals(200L, response.getBody().get(0).doctorId());
        assertEquals("X-rays Checkup", response.getBody().get(0).reason());
    }
}