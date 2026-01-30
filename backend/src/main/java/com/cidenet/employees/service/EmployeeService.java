package com.cidenet.employees.service;

import com.cidenet.employees.dto.EmployeeRequest;
import com.cidenet.employees.dto.EmployeeResponse;
import com.cidenet.employees.dto.PageResponse;
import com.cidenet.employees.exception.BusinessException;
import com.cidenet.employees.model.Employee;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import com.cidenet.employees.repository.EmployeeRepository;
import com.cidenet.employees.repository.EmployeeSpecifications;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio principal para la gestión de empleados.
 * Contiene toda la lógica de negocio para CRUD de empleados.
 */
@Service
@Transactional
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final EmailGeneratorService emailGeneratorService;

    public EmployeeService(EmployeeRepository employeeRepository, 
                          EmailGeneratorService emailGeneratorService) {
        this.employeeRepository = employeeRepository;
        this.emailGeneratorService = emailGeneratorService;
    }

    /**
     * Crea un nuevo empleado.
     */
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        logger.info("Creando nuevo empleado: {} {}", request.getPrimerNombre(), request.getPrimerApellido());
        
        // Validar fecha de ingreso
        validateFechaIngreso(request.getFechaIngreso());
        
        // Validar unicidad de identificación
        if (employeeRepository.existsByTipoIdentificacionAndNumeroIdentificacion(
                request.getTipoIdentificacion(), request.getNumeroIdentificacion())) {
            throw new BusinessException("DUPLICATE_ID", 
                    "Ya existe un empleado con el mismo tipo y número de identificación");
        }
        
        // Generar correo electrónico único
        String email = emailGeneratorService.generateEmail(
                request.getPrimerNombre(),
                request.getPrimerApellido(),
                request.getPaisEmpleo(),
                null
        );
        
        // Crear entidad
        Employee employee = Employee.builder()
                .primerApellido(request.getPrimerApellido())
                .segundoApellido(request.getSegundoApellido())
                .primerNombre(request.getPrimerNombre())
                .otrosNombres(request.getOtrosNombres())
                .paisEmpleo(request.getPaisEmpleo())
                .tipoIdentificacion(request.getTipoIdentificacion())
                .numeroIdentificacion(request.getNumeroIdentificacion())
                .correoElectronico(email)
                .fechaIngreso(request.getFechaIngreso())
                .area(request.getArea())
                .estado("Activo")
                .build();
        
        Employee saved = employeeRepository.save(employee);
        logger.info("Empleado creado con ID: {} y email: {}", saved.getId(), saved.getCorreoElectronico());
        
        return EmployeeResponse.fromEntity(saved);
    }

    /**
     * Obtiene un empleado por su ID.
     */
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        logger.debug("Buscando empleado con ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Empleado no encontrado con ID: " + id));
        
        return EmployeeResponse.fromEntity(employee);
    }

    /**
     * Actualiza un empleado existente.
     */
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        logger.info("Actualizando empleado con ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Empleado no encontrado con ID: " + id));
        
        // Validar fecha de ingreso
        validateFechaIngreso(request.getFechaIngreso());
        
        // Validar unicidad de identificación (excluyendo el empleado actual)
        if (employeeRepository.existsByTipoIdentificacionAndNumeroIdentificacionAndIdNot(
                request.getTipoIdentificacion(), request.getNumeroIdentificacion(), id)) {
            throw new BusinessException("DUPLICATE_ID", 
                    "Ya existe otro empleado con el mismo tipo y número de identificación");
        }
        
        // Verificar si cambió el nombre o apellido para regenerar email
        boolean needsNewEmail = !employee.getPrimerNombre().equals(request.getPrimerNombre()) ||
                               !employee.getPrimerApellido().equals(request.getPrimerApellido()) ||
                               !employee.getPaisEmpleo().equals(request.getPaisEmpleo());
        
        if (needsNewEmail) {
            String newEmail = emailGeneratorService.generateEmail(
                    request.getPrimerNombre(),
                    request.getPrimerApellido(),
                    request.getPaisEmpleo(),
                    id
            );
            employee.setCorreoElectronico(newEmail);
            logger.info("Email regenerado para empleado {}: {}", id, newEmail);
        }
        
        // Actualizar campos
        employee.setPrimerApellido(request.getPrimerApellido());
        employee.setSegundoApellido(request.getSegundoApellido());
        employee.setPrimerNombre(request.getPrimerNombre());
        employee.setOtrosNombres(request.getOtrosNombres());
        employee.setPaisEmpleo(request.getPaisEmpleo());
        employee.setTipoIdentificacion(request.getTipoIdentificacion());
        employee.setNumeroIdentificacion(request.getNumeroIdentificacion());
        employee.setFechaIngreso(request.getFechaIngreso());
        employee.setArea(request.getArea());
        
        Employee saved = employeeRepository.save(employee);
        logger.info("Empleado actualizado con ID: {}", saved.getId());
        
        return EmployeeResponse.fromEntity(saved);
    }

    /**
     * Elimina un empleado.
     */
    public void deleteEmployee(Long id) {
        logger.info("Eliminando empleado con ID: {}", id);
        
        if (!employeeRepository.existsById(id)) {
            throw new EntityNotFoundException("Empleado no encontrado con ID: " + id);
        }
        
        employeeRepository.deleteById(id);
        logger.info("Empleado eliminado con ID: {}", id);
    }

    /**
     * Lista empleados con filtros y paginación.
     */
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> listEmployees(
            String primerNombre,
            String otrosNombres,
            String primerApellido,
            String segundoApellido,
            TipoIdentificacion tipoIdentificacion,
            String numeroIdentificacion,
            PaisEmpleo paisEmpleo,
            String correoElectronico,
            String estado,
            int page,
            int size) {
        
        logger.debug("Listando empleados con filtros - página: {}, tamaño: {}", page, size);
        
        // Construir especificación con filtros
        Specification<Employee> spec = Specification.where(null);
        
        spec = spec.and(EmployeeSpecifications.primerNombreContains(primerNombre));
        spec = spec.and(EmployeeSpecifications.otrosNombresContains(otrosNombres));
        spec = spec.and(EmployeeSpecifications.primerApellidoContains(primerApellido));
        spec = spec.and(EmployeeSpecifications.segundoApellidoContains(segundoApellido));
        spec = spec.and(EmployeeSpecifications.tipoIdentificacionEquals(tipoIdentificacion));
        spec = spec.and(EmployeeSpecifications.numeroIdentificacionContains(numeroIdentificacion));
        spec = spec.and(EmployeeSpecifications.paisEmpleoEquals(paisEmpleo));
        spec = spec.and(EmployeeSpecifications.correoElectronicoContains(correoElectronico));
        spec = spec.and(EmployeeSpecifications.estadoEquals(estado));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);
        
        List<EmployeeResponse> content = employeePage.getContent().stream()
                .map(EmployeeResponse::fromEntity)
                .collect(Collectors.toList());
        
        return PageResponse.<EmployeeResponse>builder()
                .content(content)
                .pageNumber(employeePage.getNumber())
                .pageSize(employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages(employeePage.getTotalPages())
                .first(employeePage.isFirst())
                .last(employeePage.isLast())
                .build();
    }

    /**
     * Valida que la fecha de ingreso cumpla con las reglas de negocio.
     */
    private void validateFechaIngreso(LocalDate fechaIngreso) {
        LocalDate today = LocalDate.now();
        LocalDate oneMonthAgo = today.minusMonths(1);
        
        if (fechaIngreso.isAfter(today)) {
            throw new BusinessException("INVALID_DATE", 
                    "La fecha de ingreso no puede ser mayor a la fecha actual");
        }
        
        if (fechaIngreso.isBefore(oneMonthAgo)) {
            throw new BusinessException("INVALID_DATE", 
                    "La fecha de ingreso no puede ser menor a un mes antes de la fecha actual");
        }
    }
}
