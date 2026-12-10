package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Prescription;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.AppointmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.PrescriptionRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.PrescriptionServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrescriptionServiceImplementationTest {

    @InjectMocks
    private PrescriptionServiceImplementation prescriptionService;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    private Prescription prescription;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        appointment = new Appointment();
        appointment.setId(1L);

        prescription = new Prescription();
        prescription.setId(10L);
        prescription.setMedicationName("Ditoxate");
        prescription.setDosage("10mg");
        prescription.setFrequency("Once a day");
        prescription.setIssueDate(LocalDate.of(2025, 10, 15));
        prescription.setDurationInDays(3);
        prescription.setAppointment(appointment);
    }

    @Test
    void testCreatePrescription_Success() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.save(any(Prescription.class))).thenReturn(prescription);

        PrescriptionResponseDto response = prescriptionService.createPrescription(1L, prescription);

        assertNotNull(response);
        assertEquals("Ditoxate", response.medicationName());
        verify(prescriptionRepository, times(1)).save(prescription);
    }

    @Test
    void testCreatePrescription_AppointmentNotFound() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                prescriptionService.createPrescription(1L, prescription));
    }

    @Test
    void testGetPrescriptionById_Success() {
        when(prescriptionRepository.findById(10L)).thenReturn(Optional.of(prescription));

        PrescriptionResponseDto response = prescriptionService.getPrescriptionById(10L);

        assertNotNull(response);
        assertEquals("Ditoxate", response.medicationName());
    }

    @Test
    void testGetPrescriptionById_NotFound() {
        when(prescriptionRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                prescriptionService.getPrescriptionById(10L));
    }

    @Test
    void testUpdatePrescription_Success() {
        Prescription updated = new Prescription();
        updated.setMedicationName("Ditoxate");
        updated.setDosage("20mg");
        updated.setFrequency("Twice a day");
        updated.setIssueDate(LocalDate.of(2025, 10, 20));
        updated.setDurationInDays(5);

        when(prescriptionRepository.findById(10L)).thenReturn(Optional.of(prescription));
        when(prescriptionRepository.save(any(Prescription.class))).thenReturn(prescription);

        PrescriptionResponseDto response = prescriptionService.updatePrescription(10L, updated);

        assertEquals("Ditoxate", response.medicationName()); // original name since mock returns original
        verify(prescriptionRepository).save(any(Prescription.class));
    }

    @Test
    void testDeletePrescription_Success() {
        when(prescriptionRepository.existsById(10L)).thenReturn(true);

        prescriptionService.deletePrescription(10L);

        verify(prescriptionRepository).deleteById(10L);
    }

    @Test
    void testDeletePrescription_NotFound() {
        when(prescriptionRepository.existsById(10L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () ->
                prescriptionService.deletePrescription(10L));
    }

    @Test
    void testGetPrescriptionsByPatient() {
        when(prescriptionRepository.findByAppointment_Patient_Id(1L))
                .thenReturn(List.of(prescription));

        List<PrescriptionResponseDto> result = prescriptionService.getPrescriptionsByPatient(1L);

        assertEquals(1, result.size());
        assertEquals("Ditoxate", result.get(0).medicationName());
    }
}