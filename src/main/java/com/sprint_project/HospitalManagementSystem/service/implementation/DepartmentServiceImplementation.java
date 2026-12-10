package com.sprint_project.HospitalManagementSystem.service.implementation;


import java.util.List;
import java.util.stream.Collectors;

import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sprint_project.HospitalManagementSystem.dto.DepartmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Department;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.repository.DepartmentRepository;
import com.sprint_project.HospitalManagementSystem.service.DepartmentService;



@Service
@RequiredArgsConstructor
public class DepartmentServiceImplementation implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;
    private final ModelMapper modelMapper;

    @Override
    public DepartmentResponseDto createDepartment(Department department) {
        Department saved = departmentRepository.save(department);
        return mapToDto(saved);
    }

    @Override
    public DepartmentResponseDto updateDepartment(Long id, Department updatedDepartment) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        existing.setName(updatedDepartment.getName());
        Department saved = departmentRepository.save(existing);
        return mapToDto(saved);
    }

    @Override
    public DepartmentResponseDto getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        return mapToDto(department);
    }

    @Override
    public List<DepartmentResponseDto> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DoctorResponseDto> getDoctorsInDepartment(Long departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        return department.getDoctors().stream()
                .map(doc ->
                        new DoctorResponseDto(
                        doc.getId(),
                        doc.getName(),
                        doc.getSpecialization(),
                        departmentId)
                )
                .collect(Collectors.toList());
    }

    private DepartmentResponseDto mapToDto(Department department) {
        List<Long> doctorIds = department.getDoctors() != null
                ? department.getDoctors().stream().map(Doctor::getId).collect(Collectors.toList())
                : List.of();

        return new DepartmentResponseDto(
                department.getId(),
                department.getName(),
                doctorIds
        );
    }
}