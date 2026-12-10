package com.sprint_project.HospitalManagementSystem.service;
import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.AppointmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.DoctorRepository;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.AppointmentServiceImplementation;

import org.junit.jupiter.api.*;
import org.mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppointmentServiceImplementationTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private AppointmentServiceImplementation appointmentService;

    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        patient = new Patient();
        patient.setId(1L);

        doctor = new Doctor();
        doctor.setId(2L);

        appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDate(LocalDate.now());
        appointment.setTime(LocalTime.of(10, 30));
        appointment.setReason("Routine Checkup");
    }

    @Test
    void testBookAppointment_Success() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentResponseDto result = appointmentService.bookAppointment(1L, appointment);

        assertNotNull(result);
        assertEquals(1L, result.patientId());
        assertEquals(2L, result.doctorId());
        assertEquals("Routine Checkup", result.reason());
    }

    @Test
    void testBookAppointment_PatientNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.bookAppointment(1L, appointment));

        assertTrue(ex.getMessage().contains("Patient not found"));
    }

    @Test
    void testBookAppointment_DoctorNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.bookAppointment(1L, appointment));

        assertTrue(ex.getMessage().contains("Doctor not found"));
    }

    @Test
    void testGetAppointment_Success() {
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));

        AppointmentResponseDto result = appointmentService.getAppointment(100L);

        assertNotNull(result);
        assertEquals(100L, result.id());
    }

    @Test
    void testGetAppointment_NotFound() {
        when(appointmentRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.getAppointment(999L));

        assertTrue(ex.getMessage().contains("Appointment not found"));
    }

    @Test
    void testGetAllAppointments() {
        when(appointmentRepository.findAll()).thenReturn(List.of(appointment));

        List<AppointmentResponseDto> result = appointmentService.getAllAppointments();

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).id());
    }

    @Test
    void testUpdateAppointment_Success() {
        Appointment updated = new Appointment();
        updated.setPatient(patient);
        updated.setDoctor(doctor);
        updated.setDate(LocalDate.now().plusDays(1));
        updated.setTime(LocalTime.of(11, 0));
        updated.setReason("Updated Reason");

        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentResponseDto result = appointmentService.updateAppointment(100L, updated);

        assertNotNull(result);
        assertEquals("Updated Reason", result.reason());
    }

    @Test
    void testUpdateAppointment_NotFound() {
        when(appointmentRepository.findById(100L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.updateAppointment(100L, appointment));

        assertTrue(ex.getMessage().contains("Appointment not found"));
    }

    @Test
    void testGetAppointmentsByPatient_Success() {
        when(patientRepository.existsById(1L)).thenReturn(true);
        when(appointmentRepository.findByPatientId(1L)).thenReturn(List.of(appointment));

        List<AppointmentResponseDto> result = appointmentService.getAppointmentsByPatient(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).patientId());
    }

    @Test
    void testGetAppointmentsByPatient_NotFound() {
        when(patientRepository.existsById(1L)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.getAppointmentsByPatient(1L));

        assertTrue(ex.getMessage().contains("Patient not found"));
    }

    @Test
    void testGetAppointmentsByDoctor_Success() {
        when(doctorRepository.existsById(2L)).thenReturn(true);
        when(appointmentRepository.findByDoctorId(2L)).thenReturn(List.of(appointment));

        List<AppointmentResponseDto> result = appointmentService.getAppointmentsByDoctor(2L);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).doctorId());
    }

    @Test
    void testGetAppointmentsByDoctor_NotFound() {
        when(doctorRepository.existsById(2L)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.getAppointmentsByDoctor(2L));

        assertTrue(ex.getMessage().contains("Doctor not found"));
    }

    @Test
    void testCancelAppointment_Success() {
        when(appointmentRepository.existsById(100L)).thenReturn(true);

        appointmentService.cancelAppointment(100L);

        verify(appointmentRepository, times(1)).deleteById(100L);
    }

    @Test
    void testCancelAppointment_NotFound() {
        when(appointmentRepository.existsById(999L)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.cancelAppointment(999L));

        assertTrue(ex.getMessage().contains("Appointment not found"));
    }
}