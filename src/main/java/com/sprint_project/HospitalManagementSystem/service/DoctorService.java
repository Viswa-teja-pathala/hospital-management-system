package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import org.springframework.http.ResponseEntity;
import java.util.List;

public interface DoctorService {

    DoctorResponseDto createDoctor(Doctor doctor);

    DoctorResponseDto getDoctorById(Long id);

    DoctorResponseDto updateDoctor(Long id, Doctor doctor);

    //ResponseEntity<Void> deleteDoctor(Long id);

    List<DoctorResponseDto> getAllDoctors();

    List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId);
}

