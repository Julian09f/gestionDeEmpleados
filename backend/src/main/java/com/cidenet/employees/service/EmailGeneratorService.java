package com.cidenet.employees.service;

import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio para generar correos electrónicos únicos para empleados.
 * 
 * Formato: primer_nombre.primer_apellido@dominio
 * - Colombia: @cidenet.com.co
 * - Estados Unidos: @cidenet.com.us
 * 
 * Si existe duplicado, agrega un ID secuencial (.1, .2, etc.)
 * Apellidos compuestos se unen sin espacios (DE LA CALLE → delacalle)
 */
@Service
public class EmailGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(EmailGeneratorService.class);
    private static final Pattern EMAIL_SEQUENCE_PATTERN = Pattern.compile("^(.+?)(?:\\.(\\d+))?@(.+)$");

    private final EmployeeRepository employeeRepository;

    public EmailGeneratorService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Genera un correo electrónico único para un empleado.
     *
     * @param primerNombre   Primer nombre del empleado
     * @param primerApellido Primer apellido del empleado (puede ser compuesto)
     * @param paisEmpleo     País de empleo (determina el dominio)
     * @param excludeId      ID del empleado a excluir (para edición), puede ser null
     * @return Correo electrónico único generado
     */
    public String generateEmail(String primerNombre, String primerApellido, 
                                PaisEmpleo paisEmpleo, Long excludeId) {
        
        // Normalizar nombre: convertir a minúsculas
        String nombre = primerNombre.toLowerCase().trim();
        
        // Normalizar apellido: convertir a minúsculas y remover espacios
        // Esto maneja apellidos compuestos como "DE LA CALLE" -> "delacalle"
        String apellido = primerApellido.toLowerCase().replaceAll("\\s+", "").trim();
        
        // Obtener dominio según país
        String dominio = paisEmpleo.getDominio();
        
        // Construir correo base
        String baseEmail = nombre + "." + apellido;
        String fullBaseEmail = baseEmail + "@" + dominio;
        
        logger.debug("Generando email para: {} {} (país: {})", primerNombre, primerApellido, paisEmpleo);
        logger.debug("Email base: {}", fullBaseEmail);
        
        // Buscar correos existentes que coincidan con el base
        List<String> existingEmails = employeeRepository.findEmailsByBaseEmail(baseEmail, excludeId);
        
        if (existingEmails.isEmpty()) {
            logger.info("Email generado (sin duplicados): {}", fullBaseEmail);
            return fullBaseEmail;
        }
        
        // Extraer los números de secuencia existentes
        Set<Integer> usedSequences = new HashSet<>();
        boolean baseExists = false;
        
        for (String email : existingEmails) {
            Matcher matcher = EMAIL_SEQUENCE_PATTERN.matcher(email);
            if (matcher.matches()) {
                String emailBase = matcher.group(1);
                String sequenceStr = matcher.group(2);
                String emailDomain = matcher.group(3);
                
                // Solo considerar emails con el mismo dominio
                if (emailDomain.equals(dominio) && emailBase.equals(baseEmail)) {
                    if (sequenceStr == null) {
                        baseExists = true;
                    } else {
                        usedSequences.add(Integer.parseInt(sequenceStr));
                    }
                }
            }
        }
        
        // Si el correo base no existe, usarlo
        if (!baseExists) {
            logger.info("Email generado (base disponible): {}", fullBaseEmail);
            return fullBaseEmail;
        }
        
        // Encontrar el siguiente número secuencial disponible
        int sequence = 1;
        while (usedSequences.contains(sequence)) {
            sequence++;
        }
        
        String generatedEmail = baseEmail + "." + sequence + "@" + dominio;
        logger.info("Email generado (con secuencia {}): {}", sequence, generatedEmail);
        
        return generatedEmail;
    }

    /**
     * Valida que el correo electrónico generado tenga un formato válido.
     *
     * @param email Correo a validar
     * @return true si el formato es válido
     */
    public boolean isValidEmailFormat(String email) {
        if (email == null || email.length() > 300) {
            return false;
        }
        // Patrón básico de correo electrónico
        String emailPattern = "^[a-z0-9.]+@[a-z0-9.]+\\.[a-z]{2,}$";
        return email.matches(emailPattern);
    }
}
