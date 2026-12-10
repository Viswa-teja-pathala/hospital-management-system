package com.sprint_project.HospitalManagementSystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.sprint_project.HospitalManagementSystem.controller.AppointmentController;
import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.service.AppointmentService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

class AppointmentControllerTest {

    @Mock
    private AppointmentService appointmentService;

    @InjectMocks
    private AppointmentController appointmentController;
    private Appointment sampleAppointment;
    private AppointmentResponseDto sampleDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleAppointment = new Appointment();
        sampleAppointment.setId(1L);
        sampleAppointment.setDate(LocalDate.of(2025, 10, 13));
        sampleAppointment.setTime(LocalTime.of(10, 30));
        sampleAppointment.setReason("Routine Checkup");

        sampleDto = new AppointmentResponseDto(
                1L,
                100L, // patientId
                200L, // doctorId
                "Routine Checkup"
        );
    }
     
    @Test
    void testBookingAppointment() {
        when(appointmentService.bookAppointment(eq(100L), any(Appointment.class)))
                .thenReturn(sampleDto);

        ResponseEntity<AppointmentResponseDto> response =
                appointmentController.bookingAppointment(100L, sampleAppointment);

        assertEquals(201, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(200L, response.getBody().doctorId());
        assertEquals("Routine Checkup", response.getBody().reason());
    }

    @Test
    void testGetAppointment() {
        when(appointmentService.getAppointment(1L)).thenReturn(sampleDto);

        ResponseEntity<AppointmentResponseDto> response =
                appointmentController.getAppointment(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1L, response.getBody().id());
        assertEquals(100L, response.getBody().patientId());
        assertEquals(200L, response.getBody().doctorId());
        assertEquals("Routine Checkup", response.getBody().reason());
    }

    @Test
    void testGetAllAppointments() {
        when(appointmentService.getAllAppointments()).thenReturn(List.of(sampleDto));

        ResponseEntity<List<AppointmentResponseDto>> response =
                appointmentController.getAllAppointments();

        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getBody().isEmpty());
        assertEquals(1L, response.getBody().get(0).id());
        assertEquals(100L, response.getBody().get(0).patientId());
        assertEquals(200L, response.getBody().get(0).doctorId());
        assertEquals("Routine Checkup", response.getBody().get(0).reason());
    }

    @Test
    void testUpdateAppointment() {
        when(appointmentService.updateAppointment(eq(1L), any(Appointment.class)))
                .thenReturn(sampleDto);

        ResponseEntity<AppointmentResponseDto> response =
                appointmentController.updateAppointment(1L, sampleAppointment);
        assertEquals(1L, response.getBody().id());
        assertEquals(100L, response.getBody().patientId());
        assertEquals(200L, response.getBody().doctorId());
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Routine Checkup", response.getBody().reason());
    }

    @Test
    void testGetAppointmentsByPatient() {
        when(appointmentService.getAppointmentsByPatient(100L)).thenReturn(List.of(sampleDto));

        ResponseEntity<List<AppointmentResponseDto>> response =
                appointmentController.getAppointmentsByPatient(100L);
        assertEquals(1L, response.getBody().get(0).id());
        assertEquals(200, response.getStatusCode().value());
        assertEquals(100L, response.getBody().get(0).patientId());
        assertEquals(200L, response.getBody().get(0).doctorId());
        assertEquals("Routine Checkup", response.getBody().get(0).reason());
    }
    @Test
    void testGetAppointmentsByDoctor() {
        when(appointmentService.getAppointmentsByDoctor(200L)).thenReturn(List.of(sampleDto));

        ResponseEntity<List<AppointmentResponseDto>> response =
                appointmentController.getAppointmentsByDoctor(200L);
        assertEquals(1L, response.getBody().get(0).id());
        assertEquals(200, response.getStatusCode().value());
        assertEquals(200L, response.getBody().get(0).doctorId());
        assertEquals(100L, response.getBody().get(0).patientId());
        assertEquals("Routine Checkup", response.getBody().get(0).reason());
    }

    @Test
    void testCancelAppointment() {
        ResponseEntity<Void> response = appointmentController.cancelAppointment(1L);

        assertEquals(204, response.getStatusCode().value());
    }
}
