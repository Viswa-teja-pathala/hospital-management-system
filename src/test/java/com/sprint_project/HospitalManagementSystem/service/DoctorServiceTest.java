package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Department;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.DepartmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.DoctorRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.DoctorServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    private ModelMapper modelMapper;

    private DoctorServiceImplementation doctorService;

    private Doctor sampleDoctor;
    private Department sampleDepartment;
    private Appointment sampleAppointment;
    private Patient samplePatient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        modelMapper = new ModelMapper();
        doctorService = new DoctorServiceImplementation(doctorRepository, modelMapper, departmentRepository);

        sampleDepartment = new Department();
        sampleDepartment.setId(10L);
        sampleDepartment.setDoctors(new ArrayList<>()); // ✅ Prevent NullPointerException

        sampleDoctor = Doctor.builder()
                .id(200L)
                .name("Dr. A. Kumar")
                .specialization("Cardiology")
                .gender("Male")
                .role("Consultant")
                .department(sampleDepartment)
                .build();

        samplePatient = new Patient();
        samplePatient.setId(100L);

        sampleAppointment = new Appointment();
        sampleAppointment.setId(101L);
        sampleAppointment.setReason("X-rays Checkup");
        sampleAppointment.setDoctor(sampleDoctor);
        sampleAppointment.setPatient(samplePatient);

        sampleDoctor.setAppointments(List.of(sampleAppointment));
    }

    @Test
    void testCreateDoctor() {
        when(doctorRepository.save(any(Doctor.class))).thenReturn(sampleDoctor);

        DoctorResponseDto response = doctorService.createDoctor(sampleDoctor);

        assertNotNull(response);
        assertEquals("Dr. A. Kumar", response.name());
        assertEquals("Cardiology", response.specialization());
        assertEquals(10L, response.departmentId());
    }

    @Test
    void testGetDoctorById() {
        when(doctorRepository.findById(200L)).thenReturn(Optional.of(sampleDoctor));

        DoctorResponseDto response = doctorService.getDoctorById(200L);

        assertNotNull(response);
        assertEquals(200L, response.id());
        assertEquals("Dr. A. Kumar", response.name());
    }

    @Test
    void testGetDoctorById_NotFound() {
        when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> doctorService.getDoctorById(999L));
    }

    @Test
    void testUpdateDoctor() {
        Doctor updatedDetails = Doctor.builder()
                .name("Dr. B. Mehta")
                .specialization("Neurology")
                .gender("Female")
                .role("Surgeon")
                .department(sampleDepartment)
                .build();

        when(doctorRepository.findById(200L)).thenReturn(Optional.of(sampleDoctor));
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(sampleDepartment));
        when(doctorRepository.save(any(Doctor.class))).thenReturn(sampleDoctor);

        DoctorResponseDto response = doctorService.updateDoctor(200L, updatedDetails);

        assertNotNull(response);
        assertEquals("Dr. B. Mehta", sampleDoctor.getName());
        assertEquals("Neurology", sampleDoctor.getSpecialization());
        assertEquals(10L, response.departmentId());
    }

    @Test
    void testGetAllDoctors() {
        when(doctorRepository.findAll()).thenReturn(List.of(sampleDoctor));

        List<DoctorResponseDto> doctors = doctorService.getAllDoctors();

        assertEquals(1, doctors.size());
        assertEquals("Dr. A. Kumar", doctors.get(0).name());
    }

    @Test
    void testGetAppointmentsForDoctor() {
        when(doctorRepository.findById(200L)).thenReturn(Optional.of(sampleDoctor));

        List<AppointmentResponseDto> appointments = doctorService.getAppointmentsForDoctor(200L);

        assertEquals(1, appointments.size());
        AppointmentResponseDto dto = appointments.get(0);
        assertEquals(101L, dto.id());
        assertEquals(100L, dto.patientId());
        assertEquals(200L, dto.doctorId());
        assertEquals("X-rays Checkup", dto.reason());
    }

    @Test
    void testGetAppointmentsForDoctor_NotFound() {
        when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> doctorService.getAppointmentsForDoctor(999L));
    }
}