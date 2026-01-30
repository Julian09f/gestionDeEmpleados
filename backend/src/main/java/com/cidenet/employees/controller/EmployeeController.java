package com.cidenet.employees.controller;

import com.cidenet.employees.dto.*;
import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import com.cidenet.employees.service.EmployeeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de empleados.
 * Expone los endpoints de la API para operaciones CRUD.
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Lista empleados con filtros y paginación.
     * GET /api/employees?page=0&size=10&primerNombre=JUAN&...
     */
    @GetMapping
    public ResponseEntity<PageResponse<EmployeeResponse>> listEmployees(
            @RequestParam(required = false) String primerNombre,
            @RequestParam(required = false) String otrosNombres,
            @RequestParam(required = false) String primerApellido,
            @RequestParam(required = false) String segundoApellido,
            @RequestParam(required = false) TipoIdentificacion tipoIdentificacion,
            @RequestParam(required = false) String numeroIdentificacion,
            @RequestParam(required = false) PaisEmpleo paisEmpleo,
            @RequestParam(required = false) String correoElectronico,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("GET /api/employees - Listando empleados (página: {}, tamaño: {})", page, size);
        
        PageResponse<EmployeeResponse> response = employeeService.listEmployees(
                primerNombre, otrosNombres, primerApellido, segundoApellido,
                tipoIdentificacion, numeroIdentificacion, paisEmpleo,
                correoElectronico, estado, page, size
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene un empleado por su ID.
     * GET /api/employees/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployee(@PathVariable Long id) {
        logger.info("GET /api/employees/{} - Obteniendo empleado", id);
        
        EmployeeResponse response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Crea un nuevo empleado.
     * POST /api/employees
     */
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest request) {
        logger.info("POST /api/employees - Creando empleado: {} {}", 
                request.getPrimerNombre(), request.getPrimerApellido());
        
        EmployeeResponse response = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Actualiza un empleado existente.
     * PUT /api/employees/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        
        logger.info("PUT /api/employees/{} - Actualizando empleado", id);
        
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un empleado.
     * DELETE /api/employees/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        logger.info("DELETE /api/employees/{} - Eliminando empleado", id);
        
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtiene las opciones para los selectores del formulario.
     * GET /api/employees/options
     */
    @GetMapping("/options")
    public ResponseEntity<OptionsResponse> getOptions() {
        logger.debug("GET /api/employees/options - Obteniendo opciones de formulario");
        
        List<OptionsResponse.EnumOption> paises = Arrays.stream(PaisEmpleo.values())
                .map(p -> OptionsResponse.EnumOption.builder()
                        .value(p.name())
                        .label(p.getDisplayName())
                        .build())
                .collect(Collectors.toList());
        
        List<OptionsResponse.EnumOption> tiposId = Arrays.stream(TipoIdentificacion.values())
                .map(t -> OptionsResponse.EnumOption.builder()
                        .value(t.name())
                        .label(t.getDisplayName())
                        .build())
                .collect(Collectors.toList());
        
        List<OptionsResponse.EnumOption> areas = Arrays.stream(Area.values())
                .map(a -> OptionsResponse.EnumOption.builder()
                        .value(a.name())
                        .label(a.getDisplayName())
                        .build())
                .collect(Collectors.toList());
        
        OptionsResponse response = OptionsResponse.builder()
                .paises(paises)
                .tiposIdentificacion(tiposId)
                .areas(areas)
                .build();
        
        return ResponseEntity.ok(response);
    }
}
