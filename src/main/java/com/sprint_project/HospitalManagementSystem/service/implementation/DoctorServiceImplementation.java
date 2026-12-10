package com.sprint_project.HospitalManagementSystem.service.implementation;



import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Department;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.AppointmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.DepartmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.DoctorRepository;
import com.sprint_project.HospitalManagementSystem.service.DoctorService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorServiceImplementation implements DoctorService {


    private final DoctorRepository doctorRepository;
    private final ModelMapper modelMapper;
    private final DepartmentRepository departmentRepository;

    @Override
    public DoctorResponseDto createDoctor(Doctor doctor) {
        Doctor savedDoctor = doctorRepository.save(doctor);
        return mapToDto(savedDoctor);
    }

    @Override
    public DoctorResponseDto getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
        return mapToDto(doctor);
    }

    @Override
    public DoctorResponseDto updateDoctor(Long id, Doctor doctorDetails) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));


        modelMapper.map(doctorDetails, doctor);

        //setting department
        Department department = departmentRepository.findById(doctorDetails.getDepartment().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + doctorDetails.getDepartment().getId()));
        doctor.setDepartment(department);

        //updating in department repo
        if (!department.getDoctors().contains(doctor)) {
            department.getDoctors().add(doctor);
        }

        Doctor updatedDoctor = doctorRepository.save(doctor);
        return mapToDto(updatedDoctor);
    }

    @Override
    public List<DoctorResponseDto> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));

        return doctor.getAppointments().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private AppointmentResponseDto mapToDto(Appointment appointment) {
        return new AppointmentResponseDto(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getDoctor().getId(),
                appointment.getReason()
        );
    }

    private DoctorResponseDto mapToDto(Doctor doctor) {
        return new DoctorResponseDto(
                doctor.getId(),
                doctor.getName(),
                doctor.getSpecialization(),
                doctor.getDepartment() != null ? doctor.getDepartment().getId() : null
        );
    }
}
