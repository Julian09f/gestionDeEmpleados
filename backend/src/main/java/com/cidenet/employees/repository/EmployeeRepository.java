package com.cidenet.employees.repository;

import com.cidenet.employees.model.Employee;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Employee.
 * Extiende JpaSpecificationExecutor para soportar consultas dinámicas con filtros.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    /**
     * Busca un empleado por tipo y número de identificación.
     */
    Optional<Employee> findByTipoIdentificacionAndNumeroIdentificacion(
            TipoIdentificacion tipoIdentificacion, 
            String numeroIdentificacion
    );

    /**
     * Verifica si existe un empleado con el mismo tipo y número de identificación,
     * excluyendo un ID específico (para actualizaciones).
     */
    boolean existsByTipoIdentificacionAndNumeroIdentificacionAndIdNot(
            TipoIdentificacion tipoIdentificacion, 
            String numeroIdentificacion, 
            Long id
    );

    /**
     * Verifica si existe un empleado con el mismo tipo y número de identificación.
     */
    boolean existsByTipoIdentificacionAndNumeroIdentificacion(
            TipoIdentificacion tipoIdentificacion, 
            String numeroIdentificacion
    );

    /**
     * Busca empleados por correo electrónico base (sin el número secuencial).
     * Se usa para generar correos únicos.
     */
    @Query("SELECT e.correoElectronico FROM Employee e WHERE e.correoElectronico LIKE :baseEmail% AND (:excludeId IS NULL OR e.id != :excludeId)")
    List<String> findEmailsByBaseEmail(@Param("baseEmail") String baseEmail, @Param("excludeId") Long excludeId);

    /**
     * Verifica si existe un empleado con un correo electrónico específico.
     */
    boolean existsByCorreoElectronico(String correoElectronico);

    /**
     * Verifica si existe un empleado con un correo electrónico específico,
     * excluyendo un ID específico.
     */
    boolean existsByCorreoElectronicoAndIdNot(String correoElectronico, Long id);
}
