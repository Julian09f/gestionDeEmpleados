import axios from 'axios'

// Base URL del backend
const API_BASE_URL = 'http://localhost:8080/api'

// Instancia de Axios con configuración base
const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    }
})

/**
 * API de empleados
 */
export const employeeApi = {
    /**
     * Obtiene las opciones para los selectores (países, tipos de ID, áreas)
     */
    getOptions: async () => {
        const response = await api.get('/employees/options')
        return response.data
    },

    /**
     * Lista empleados con filtros y paginación
     */
    listEmployees: async (params = {}) => {
        const response = await api.get('/employees', { params })
        return response.data
    },

    /**
     * Obtiene un empleado por su ID
     */
    getEmployee: async (id) => {
        const response = await api.get(`/employees/${id}`)
        return response.data
    },

    /**
     * Crea un nuevo empleado
     */
    createEmployee: async (data) => {
        const response = await api.post('/employees', data)
        return response.data
    },

    /**
     * Actualiza un empleado existente
     */
    updateEmployee: async (id, data) => {
        const response = await api.put(`/employees/${id}`, data)
        return response.data
    },

    /**
     * Elimina un empleado
     */
    deleteEmployee: async (id) => {
        await api.delete(`/employees/${id}`)
    }
}

export default api
