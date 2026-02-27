package com.employee.EmpDTO.service.impl;

import com.employee.EmpDTO.Exceptions.EmployeeNotFoundException;
import com.employee.EmpDTO.Exceptions.FileIsEmptyException;
import com.employee.EmpDTO.Exceptions.PathIsEmptyException;
import com.employee.EmpDTO.exchange.request.EmployeeRequestDTO;
import com.employee.EmpDTO.exchange.response.EmployeeResponseDTO;
import com.employee.EmpDTO.mapper.MapStruct;
import com.employee.EmpDTO.model.Department;
import com.employee.EmpDTO.model.Employee;
import com.employee.EmpDTO.repository.DepartmentRepository;
import com.employee.EmpDTO.repository.EmployeeRepository;
import com.employee.EmpDTO.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;


@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    private final String uploadDir = "uploads/";

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private MapStruct mapStruct;

    public String addEmployee(EmployeeRequestDTO employeeRequestDTO) {

        Employee employee = mapStruct.toEntity(employeeRequestDTO);

        Department department = departmentRepository.findByName(employeeRequestDTO.getDepartmentName()).orElseGet(() -> {
                    Department newDept = new Department();
                    newDept.setName(employeeRequestDTO.getDepartmentName());
                    return departmentRepository.save(newDept);
                });

        employee.setDepartment(department);

        employeeRepository.save(employee);

        return "Success";
    }

    @Cacheable("employees")
    public EmployeeResponseDTO getEmployeeByIdMapStruct(Long id) {

        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

        return mapStruct.toDto(employee);
    }

    @CacheEvict(value = "employees", allEntries = true)
    public String deleteEmployee(Long id)
    {
        if(employeeRepository.existsById(id))
        {
            employeeRepository.deleteById(id);
            return "Success";
        }
        else
        {
            return "Employee Not Found";
        }
    }

    @Cacheable("employees")
    public Page<EmployeeResponseDTO> getEmployees(String department, int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employeePage;

        if (department != null && !department.isBlank())
        {
            employeePage = employeeRepository.findByDepartment_Name(department, pageable);
        }
        else
        {
            employeePage = employeeRepository.findAll(pageable);
        }

        return employeePage.map(employee -> mapStruct.toDto(employee));
    }

    public void uploadResume(Long id, MultipartFile file) throws IOException {

        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException("Employee with id " + id + " is not Found" ));

        if (file.isEmpty()) {
            throw new FileIsEmptyException("File is empty");
        }

        File directory = new File(uploadDir);
        if (!directory.exists())
        {
            directory.mkdirs();
        }

        String fileName = id + "_" + file.getOriginalFilename();
        String filePath = uploadDir + fileName;

        Files.copy(file.getInputStream(), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

        employee.setResumePath(filePath);
        employeeRepository.save(employee);
    }

    public Resource downloadResume(Long id) throws IOException {

        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        if (employee.getResumePath() == null) {
            throw new PathIsEmptyException("Resume not uploaded");
        }

        Path path = Paths.get(employee.getResumePath());
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new FileNotFoundException("File not found");
        }

        return resource;
    }
}



