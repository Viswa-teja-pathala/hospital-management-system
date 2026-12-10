package com.sprint_project.HospitalManagementSystem;

import com.sprint_project.HospitalManagementSystem.controller.PrescriptionController;
import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Prescription;
import com.sprint_project.HospitalManagementSystem.service.PrescriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;

class PrescriptionControllerTest {

    @Mock
    private PrescriptionService prescriptionService;

    @InjectMocks
    private PrescriptionController prescriptionController;

    private Prescription samplePrescription;
    private PrescriptionResponseDto sampleDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        samplePrescription = new Prescription();
        samplePrescription.setMedicationName("Paracetamol");
        samplePrescription.setDosage("500mg");
        samplePrescription.setFrequency("Twice a day");
        samplePrescription.setIssueDate(LocalDate.now());
        samplePrescription.setDurationInDays(5);

        sampleDto = new PrescriptionResponseDto(1L, "Paracetamol", "Twice a day", 10L);
    }

    @Test
    void testCreatePrescription() {
        when(prescriptionService.createPrescription(eq(10L), any(Prescription.class)))
                .thenReturn(sampleDto);

        ResponseEntity<PrescriptionResponseDto> response =
                prescriptionController.createPrescription(10L, samplePrescription);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Paracetamol", response.getBody().medicationName());
    }

    @Test
    void testGetPrescriptionById() {
        when(prescriptionService.getPrescriptionById(1L)).thenReturn(sampleDto);

        ResponseEntity<PrescriptionResponseDto> response =
                prescriptionController.getPrescriptionById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void testUpdatePrescription() {
        PrescriptionResponseDto updatedDto = new PrescriptionResponseDto(1L, "UpdatedMed", "Once a day", 30L);
        when(prescriptionService.updatePrescription(eq(1L), any(Prescription.class)))
                .thenReturn(updatedDto);

        ResponseEntity<PrescriptionResponseDto> response =
                prescriptionController.updatePrescription(1L, samplePrescription);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("UpdatedMed", response.getBody().medicationName());
    }

    @Test
    void testDeletePrescription() {
        doNothing().when(prescriptionService).deletePrescription(1L);

        ResponseEntity<Void> response = prescriptionController.deletePrescription(1L);

        assertEquals(204, response.getStatusCode().value());
    }

    @Test
    void testGetPrescriptionsByPatient() {
        when(prescriptionService.getPrescriptionsByPatient(5L))
                .thenReturn(List.of(sampleDto));

        ResponseEntity<List<PrescriptionResponseDto>> response =
                prescriptionController.getPrescriptionsByPatient(5L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("Paracetamol", response.getBody().get(0).medicationName());
    }
}