package com.sprint_project.HospitalManagementSystem;

import com.sprint_project.HospitalManagementSystem.controller.PatientController;
import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PatientResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @InjectMocks
    private PatientController patientController;

    @Mock
    private PatientService patientService;

    private Patient patient;
    private PatientResponseDto patientDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        patient = new Patient();
        patient.setId(1L);
        patient.setName("John Doe");

        patientDto = new PatientResponseDto(1L, "John Doe", "john@example.com", "Male", 123L);
    }

    @Test
    void testRegisterPatient_Success() {
        when(patientService.registerPatient(patient)).thenReturn(patientDto);

        ResponseEntity<PatientResponseDto> response = patientController.registerPatient(patient);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("John Doe", response.getBody().name()); 
    }

	@Test
	void testRegisterPatient_NullRequest() {
	    when(patientService.registerPatient(null)).thenThrow(new NullPointerException("Patient cannot be null"));
	
	    assertThrows(NullPointerException.class, () -> patientController.registerPatient(null));
	}

    @Test
    void testGetPatientById_Success() {
        when(patientService.getPatientById(1L)).thenReturn(patientDto);

        ResponseEntity<PatientResponseDto> response = patientController.getPatientById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void testGetPatientById_NotFound() {
        when(patientService.getPatientById(99L)).thenThrow(new RuntimeException("Patient not found"));

        assertThrows(RuntimeException.class, () -> patientController.getPatientById(99L));
    }

    @Test
    void testUpdatePatient_Success() {
        when(patientService.updatePatient(1L, patient)).thenReturn(patientDto);

        ResponseEntity<PatientResponseDto> response = patientController.updatePatient(1L, patient);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("John Doe", response.getBody().name());
    }

    @Test
    void testUpdatePatient_InvalidId() {
        when(patientService.updatePatient(99L, patient)).thenThrow(new RuntimeException("Patient not found"));

        assertThrows(RuntimeException.class, () -> patientController.updatePatient(99L, patient));
    }

    @Test
    void testGetPatientAppointments_Success() {
        List<AppointmentResponseDto> appointments = Arrays.asList(
            new AppointmentResponseDto(1L, 100L, 200L, "Routine Checkup"),
            new AppointmentResponseDto(2L, 101L, 201L, "Follow-up")
        );
        when(patientService.getPatientAppointments(1L)).thenReturn(appointments);

        ResponseEntity<List<AppointmentResponseDto>> response = patientController.getPatientAppointments(1L);

        assertEquals(2, response.getBody().size());
        assertEquals("Routine Checkup", response.getBody().get(0).reason());
    }

    @Test
    void testGetPatientAppointments_EmptyList() {
        when(patientService.getPatientAppointments(1L)).thenReturn(Collections.emptyList());

        ResponseEntity<List<AppointmentResponseDto>> response = patientController.getPatientAppointments(1L);

        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testGetPatientPrescriptions_Success() {
        List<PrescriptionResponseDto> prescriptions = Arrays.asList(
            new PrescriptionResponseDto(1L, "Paracetamol", "Twice daily", 101L)
        );
        when(patientService.getPatientPrescriptions(1L)).thenReturn(prescriptions);

        ResponseEntity<List<PrescriptionResponseDto>> response = patientController.getPatientPrescriptions(1L);

        assertEquals(1, response.getBody().size());
        assertEquals("Paracetamol", response.getBody().get(0).medicationName());
        assertEquals("Twice daily", response.getBody().get(0).frequency());
        assertEquals(101L, response.getBody().get(0).appointmentId());
    }

    @Test
    void testGetPatientPrescriptions_EmptyList() {
        when(patientService.getPatientPrescriptions(1L)).thenReturn(Collections.emptyList());

        ResponseEntity<List<PrescriptionResponseDto>> response = patientController.getPatientPrescriptions(1L);

        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testGetAllPatients_Success() {
        List<PatientResponseDto> patients = Arrays.asList(patientDto);
        when(patientService.getAllPatients(0, 10)).thenReturn(patients);

        ResponseEntity<List<PatientResponseDto>> response = patientController.getAllPatients(0, 10);

        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetAllPatients_InvalidPagination() {
        when(patientService.getAllPatients(-1, 10)).thenThrow(new IllegalArgumentException("Invalid page number"));

        assertThrows(IllegalArgumentException.class, () -> patientController.getAllPatients(-1, 10));
    }
}