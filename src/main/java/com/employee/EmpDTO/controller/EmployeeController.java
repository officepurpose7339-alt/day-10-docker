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
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


@Tag(name = "Employee", description = "Employee based operations")
@RestController
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    @Autowired
    EmployeeServiceImpl employeeServiceImpl;

    @Operation(summary = "Add a new employee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee added"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user")
    })
    @PostMapping("/emp")
    public String addEmployee(@Valid @RequestBody EmployeeRequestDTO employeeRequestDTO)
    {
        return employeeService.addEmployee(employeeRequestDTO);
    }

    @Operation(summary = "Get employee by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Record received"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user")
    })
    @GetMapping("/empmapstruct/{id}")
    public EmployeeResponseDTO getEmployeeByIdMapStruct(@PathVariable Long id)
    {
        return employeeService.getEmployeeByIdMapStruct(id);
    }

    @Operation(summary = "Get all employees based on page details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Records received"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user")
    })
    @GetMapping("/employees")
    public Page<EmployeeResponseDTO> getEmployees(@RequestParam(required = false) String department, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String direction)
    {
        return employeeService.getEmployees(department, page, size, sortBy, direction);
    }

    @Operation(summary = "Add a new employee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user")
    })
    @DeleteMapping("/emp/{id}")
    public String deleteEmployee(@PathVariable Long id)
    {
        return employeeService.deleteEmployee(id);
    }


    @Operation(summary = "Upload resume for existing employee records")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resume uploaded successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @PostMapping("emp/{id}/upload-resume")
    public ResponseEntity<String> uploadResume(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException
    {
        employeeServiceImpl.uploadResume(id, file);
        return ResponseEntity.ok("Resume uploaded successfully");
    }

    @Operation(summary = "Downloading resume from existing employee records")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resume downloaded successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized user"),
            @ApiResponse(responseCode = "404", description = "No resume found for the record")
    })
    @GetMapping("emp/{id}/download-resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) throws IOException
    {
        Resource resource = employeeServiceImpl.downloadResume(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume.pdf\"").body(resource);
    }
}