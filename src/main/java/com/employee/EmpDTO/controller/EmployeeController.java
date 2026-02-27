package com.employee.EmpDTO.controller;

import com.employee.EmpDTO.service.EmployeeService;
import com.employee.EmpDTO.exchange.request.EmployeeRequestDTO;
import com.employee.EmpDTO.exchange.response.EmployeeResponseDTO;
import com.employee.EmpDTO.service.impl.EmployeeServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import org.springframework.core.io.Resource;


@RestController
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    @Autowired
    EmployeeServiceImpl employeeServiceImpl;

    @PostMapping("/emp")
    public String addEmployee(@Valid @RequestBody EmployeeRequestDTO employeeRequestDTO)
    {
        return employeeService.addEmployee(employeeRequestDTO);
    }

    @GetMapping("/empmapstruct/{id}")
    public EmployeeResponseDTO getEmployeeByIdMapStruct(@PathVariable Long id)
    {
        return employeeService.getEmployeeByIdMapStruct(id);
    }

    @GetMapping("/employees")
    public Page<EmployeeResponseDTO> getEmployees(@RequestParam(required = false) String department, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String direction)
    {
        return employeeService.getEmployees(department, page, size, sortBy, direction);
    }

    @DeleteMapping("/emp/{id}")
    public String deleteEmployee(@PathVariable Long id)
    {
        return employeeService.deleteEmployee(id);
    }

    @PostMapping("emp/{id}/upload-resume")
    public ResponseEntity<String> uploadResume(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException
    {
        employeeServiceImpl.uploadResume(id, file);
        return ResponseEntity.ok("Resume uploaded successfully");
    }

    @GetMapping("emp/{id}/download-resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) throws IOException
    {
        Resource resource = employeeServiceImpl.downloadResume(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume.pdf\"").body(resource);
    }
}