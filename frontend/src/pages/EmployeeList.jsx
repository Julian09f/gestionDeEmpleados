import { useState, useEffect, useCallback } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { toast } from 'react-toastify'
import { employeeApi } from '../api/employeeApi'
import ConfirmModal from '../components/ConfirmModal'
import Pagination from '../components/Pagination'

/**
 * Página principal de consulta de empleados.
 * Lista todos los empleados con filtros, paginación y acciones CRUD.
 */
function EmployeeList() {
    const navigate = useNavigate()

    // Estado de datos
    const [employees, setEmployees] = useState([])
    const [loading, setLoading] = useState(true)
    const [options, setOptions] = useState({ paises: [], tiposIdentificacion: [], areas: [] })

    // Estado de paginación
    const [page, setPage] = useState(0)
    const [totalPages, setTotalPages] = useState(0)
    const [totalElements, setTotalElements] = useState(0)

    // Estado de filtros
    const [filters, setFilters] = useState({
        primerNombre: '',
        otrosNombres: '',
        primerApellido: '',
        segundoApellido: '',
        tipoIdentificacion: '',
        numeroIdentificacion: '',
        paisEmpleo: '',
        correoElectronico: '',
        estado: ''
    })

    // Estado del modal de confirmación
    const [deleteModal, setDeleteModal] = useState({ isOpen: false, employee: null })

    /**
     * Carga las opciones de los selectores
     */
    useEffect(() => {
        const loadOptions = async () => {
            try {
                const data = await employeeApi.getOptions()
                setOptions(data)
            } catch (error) {
                console.error('Error loading options:', error)
            }
        }
        loadOptions()
    }, [])

    /**
     * Carga la lista de empleados
     */
    const loadEmployees = useCallback(async () => {
        setLoading(true)
        try {
            // Construir parámetros de búsqueda
            const params = {
                page,
                size: 10,
                ...Object.fromEntries(
                    Object.entries(filters).filter(([_, v]) => v !== '')
                )
            }

            const data = await employeeApi.listEmployees(params)
            setEmployees(data.content)
            setTotalPages(data.totalPages)
            setTotalElements(data.totalElements)
        } catch (error) {
            console.error('Error loading employees:', error)
            toast.error('Error al cargar los empleados')
        } finally {
            setLoading(false)
        }
    }, [page, filters])

    useEffect(() => {
        loadEmployees()
    }, [loadEmployees])

    /**
     * Maneja el cambio en los filtros
     */
    const handleFilterChange = (field, value) => {
        setFilters(prev => ({ ...prev, [field]: value }))
        setPage(0) // Reset page when filters change
    }

    /**
     * Limpia todos los filtros
     */
    const clearFilters = () => {
        setFilters({
            primerNombre: '',
            otrosNombres: '',
            primerApellido: '',
            segundoApellido: '',
            tipoIdentificacion: '',
            numeroIdentificacion: '',
            paisEmpleo: '',
            correoElectronico: '',
            estado: ''
        })
        setPage(0)
    }

    /**
     * Abre el modal de confirmación de eliminación
     */
    const handleDeleteClick = (employee) => {
        setDeleteModal({ isOpen: true, employee })
    }

    /**
     * Confirma la eliminación del empleado
     */
    const confirmDelete = async () => {
        if (!deleteModal.employee) return

        try {
            await employeeApi.deleteEmployee(deleteModal.employee.id)
            toast.success('Empleado eliminado correctamente')
            loadEmployees()
        } catch (error) {
            console.error('Error deleting employee:', error)
            toast.error('Error al eliminar el empleado')
        } finally {
            setDeleteModal({ isOpen: false, employee: null })
        }
    }

    /**
     * Formatea nombres completos
     */
    const formatFullName = (employee) => {
        const parts = [
            employee.primerNombre,
            employee.otrosNombres,
            employee.primerApellido,
            employee.segundoApellido
        ].filter(Boolean)
        return parts.join(' ')
    }

    return (
        <div>
            <div className="card">
                <div className="card-header">
                    <div>
                        <h1 className="card-title">Empleados</h1>
                        <p className="card-subtitle">Gestión de empleados de Cidenet S.A.S.</p>
                    </div>
                    <Link to="/registro" className="btn btn-primary">
                        <span>+</span>
                        <span>Nuevo Empleado</span>
                    </Link>
                </div>

                {/* Filtros */}
                <div className="filters">
                    <div className="filter-group">
                        <label className="filter-label">Primer Nombre</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.primerNombre}
                            onChange={(e) => handleFilterChange('primerNombre', e.target.value.toUpperCase())}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Otros Nombres</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.otrosNombres}
                            onChange={(e) => handleFilterChange('otrosNombres', e.target.value.toUpperCase())}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Primer Apellido</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.primerApellido}
                            onChange={(e) => handleFilterChange('primerApellido', e.target.value.toUpperCase())}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Segundo Apellido</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.segundoApellido}
                            onChange={(e) => handleFilterChange('segundoApellido', e.target.value.toUpperCase())}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Tipo Identificación</label>
                        <select
                            className="form-select filter-input"
                            value={filters.tipoIdentificacion}
                            onChange={(e) => handleFilterChange('tipoIdentificacion', e.target.value)}
                        >
                            <option value="">Todos</option>
                            {options.tiposIdentificacion.map(tipo => (
                                <option key={tipo.value} value={tipo.value}>{tipo.label}</option>
                            ))}
                        </select>
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Número Identificación</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.numeroIdentificacion}
                            onChange={(e) => handleFilterChange('numeroIdentificacion', e.target.value)}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">País del Empleo</label>
                        <select
                            className="form-select filter-input"
                            value={filters.paisEmpleo}
                            onChange={(e) => handleFilterChange('paisEmpleo', e.target.value)}
                        >
                            <option value="">Todos</option>
                            {options.paises.map(pais => (
                                <option key={pais.value} value={pais.value}>{pais.label}</option>
                            ))}
                        </select>
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Correo Electrónico</label>
                        <input
                            type="text"
                            className="form-input filter-input"
                            value={filters.correoElectronico}
                            onChange={(e) => handleFilterChange('correoElectronico', e.target.value.toLowerCase())}
                            placeholder="Buscar..."
                        />
                    </div>

                    <div className="filter-group">
                        <label className="filter-label">Estado</label>
                        <select
                            className="form-select filter-input"
                            value={filters.estado}
                            onChange={(e) => handleFilterChange('estado', e.target.value)}
                        >
                            <option value="">Todos</option>
                            <option value="Activo">Activo</option>
                        </select>
                    </div>

                    <div className="filter-actions">
                        <button className="btn btn-secondary btn-sm" onClick={clearFilters}>
                            Limpiar
                        </button>
                    </div>
                </div>

                {/* Tabla de empleados */}
                {loading ? (
                    <div className="loading">
                        <div className="loading-spinner"></div>
                        <p className="loading-text">Cargando empleados...</p>
                    </div>
                ) : employees.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-state-icon">👥</div>
                        <h3 className="empty-state-title">No hay empleados</h3>
                        <p className="empty-state-message">
                            {Object.values(filters).some(v => v !== '')
                                ? 'No se encontraron empleados con los filtros seleccionados.'
                                : 'Aún no hay empleados registrados en el sistema.'}
                        </p>
                        <Link to="/registro" className="btn btn-primary">
                            Registrar primer empleado
                        </Link>
                    </div>
                ) : (
                    <>
                        <div className="table-container">
                            <table className="table">
                                <thead>
                                    <tr>
                                        <th>Nombre Completo</th>
                                        <th>País</th>
                                        <th>Tipo ID</th>
                                        <th>Número ID</th>
                                        <th>Correo Electrónico</th>
                                        <th>Área</th>
                                        <th>Estado</th>
                                        <th>Fecha Ingreso</th>
                                        <th>Acciones</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {employees.map(employee => (
                                        <tr key={employee.id}>
                                            <td>{formatFullName(employee)}</td>
                                            <td>{employee.paisEmpleoDisplay}</td>
                                            <td>{employee.tipoIdentificacionDisplay}</td>
                                            <td>{employee.numeroIdentificacion}</td>
                                            <td>
                                                <span style={{ color: 'var(--color-accent-cyan)', fontFamily: 'monospace' }}>
                                                    {employee.correoElectronico}
                                                </span>
                                            </td>
                                            <td>{employee.areaDisplay}</td>
                                            <td>
                                                <span className="badge badge-success">{employee.estado}</span>
                                            </td>
                                            <td>{employee.fechaIngreso}</td>
                                            <td>
                                                <div className="table-actions">
                                                    <button
                                                        className="btn btn-secondary btn-sm"
                                                        onClick={() => navigate(`/editar/${employee.id}`)}
                                                        title="Editar"
                                                    >
                                                        ✏️
                                                    </button>
                                                    <button
                                                        className="btn btn-danger btn-sm"
                                                        onClick={() => handleDeleteClick(employee)}
                                                        title="Eliminar"
                                                    >
                                                        🗑️
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        <Pagination
                            currentPage={page}
                            totalPages={totalPages}
                            totalElements={totalElements}
                            onPageChange={setPage}
                        />
                    </>
                )}
            </div>

            {/* Modal de confirmación de eliminación */}
            <ConfirmModal
                isOpen={deleteModal.isOpen}
                title="Eliminar Empleado"
                message={`¿Está seguro de que desea eliminar el empleado ${deleteModal.employee ? formatFullName(deleteModal.employee) : ''}?`}
                onConfirm={confirmDelete}
                onCancel={() => setDeleteModal({ isOpen: false, employee: null })}
                confirmText="Sí"
                cancelText="No"
                variant="danger"
            />
        </div>
    )
}

export default EmployeeList
