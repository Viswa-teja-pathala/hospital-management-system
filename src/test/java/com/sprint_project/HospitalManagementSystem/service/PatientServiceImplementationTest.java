package com.sprint_project.HospitalManagementSystem.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.sprint_project.HospitalManagementSystem.dto.*;
import com.sprint_project.HospitalManagementSystem.entity.*;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.repository.PrescriptionRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.PatientServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class PatientServiceImplementationTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @InjectMocks
    private PatientServiceImplementation patientService;

    private Patient patient;
    private Insurance insurance;


	@BeforeEach
	void setUp() {
	    MockitoAnnotations.openMocks(this);
	
	    insurance = new Insurance();
	    insurance.setId(100L);
	
	    patient = new Patient();
	    patient.setId(1L);
	    patient.setName("John Doe");
	    patient.setEmail("john@example.com");
	    patient.setGender("Male");
	    patient.setBirthDate(LocalDate.of(1990, 1, 1));
	    patient.setBloodGroup("O+");
	    patient.setCreatedAt(LocalDateTime.now());
	    patient.setInsurance(insurance);
	}

	@Test
	void testRegisterPatient_withInsurance() {
	    when(patientRepository.save(any(Patient.class))).thenReturn(patient);
	
	    PatientResponseDto response = patientService.registerPatient(patient);
	
	    assertEquals("John Doe", response.name());
	    assertEquals("john@example.com", response.email());
	    assertEquals("Male", response.gender());
	    assertEquals(100L, response.insuranceId());
	    verify(patientRepository).save(patient);
	}

    @Test
    void testGetPatientById_found() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        PatientResponseDto response = patientService.getPatientById(1L);
        assertEquals("John Doe", response.name());
    }

    @Test
    void testGetPatientById_notFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientById(1L));
    }

    @Test
    void testUpdatePatient_success() {
        Patient updated = new Patient();
        updated.setName("Jane Doe");
        updated.setEmail("jane@example.com");
        updated.setGender("Female");
        updated.setBirthDate(LocalDate.of(1985, 5, 5));
        updated.setBloodGroup("A+");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(updated);

        PatientResponseDto response = patientService.updatePatient(1L, updated);
        assertEquals("Jane Doe", response.name());
    }

    @Test
    void testGetPatientAppointments_emptyList() {
        patient.setAppointments(Collections.emptyList());
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        List<AppointmentResponseDto> appointments = patientService.getPatientAppointments(1L);
        assertTrue(appointments.isEmpty());
    }

    @Test
    void testGetPatientPrescriptions_emptyList() {
        when(prescriptionRepository.findByAppointment_Patient_Id(1L)).thenReturn(Collections.emptyList());
        List<PrescriptionResponseDto> prescriptions = patientService.getPatientPrescriptions(1L);
        assertTrue(prescriptions.isEmpty());
    }

    @Test
    void testGetAllPatients_returnsList() {
        Patient patient2 = new Patient();
        patient2.setId(2L);
        patient2.setName("Alice");
        patient2.setEmail("alice@example.com");
        patient2.setGender("Female");

        when(patientRepository.findAll()).thenReturn(Arrays.asList(patient, patient2));

        List<PatientResponseDto> patients = patientService.getAllPatients(0, 10);
        assertEquals(2, patients.size());
    }
}