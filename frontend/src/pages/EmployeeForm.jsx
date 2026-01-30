import { useState, useEffect } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { toast } from 'react-toastify'
import { employeeApi } from '../api/employeeApi'

/**
 * Formulario de registro/edición de empleados.
 * Maneja validaciones en tiempo real y envío de datos al backend.
 */
function EmployeeForm() {
    const { id } = useParams()
    const navigate = useNavigate()
    const isEditing = Boolean(id)

    // Estado del formulario
    const [formData, setFormData] = useState({
        primerApellido: '',
        segundoApellido: '',
        primerNombre: '',
        otrosNombres: '',
        paisEmpleo: '',
        tipoIdentificacion: '',
        numeroIdentificacion: '',
        fechaIngreso: '',
        area: ''
    })

    // Estado de metadatos (solo lectura)
    const [metadata, setMetadata] = useState({
        correoElectronico: '',
        estado: 'Activo',
        fechaRegistro: '',
        fechaEdicion: ''
    })

    // Estado de opciones y errores
    const [options, setOptions] = useState({ paises: [], tiposIdentificacion: [], areas: [] })
    const [errors, setErrors] = useState({})
    const [loading, setLoading] = useState(false)
    const [loadingData, setLoadingData] = useState(isEditing)

    /**
     * Carga las opciones para los selectores
     */
    useEffect(() => {
        const loadOptions = async () => {
            try {
                const data = await employeeApi.getOptions()
                setOptions(data)
            } catch (error) {
                console.error('Error loading options:', error)
                toast.error('Error al cargar las opciones del formulario')
            }
        }
        loadOptions()
    }, [])

    /**
     * Carga los datos del empleado si estamos editando
     */
    useEffect(() => {
        if (!isEditing) return

        const loadEmployee = async () => {
            try {
                const employee = await employeeApi.getEmployee(id)
                setFormData({
                    primerApellido: employee.primerApellido || '',
                    segundoApellido: employee.segundoApellido || '',
                    primerNombre: employee.primerNombre || '',
                    otrosNombres: employee.otrosNombres || '',
                    paisEmpleo: employee.paisEmpleo || '',
                    tipoIdentificacion: employee.tipoIdentificacion || '',
                    numeroIdentificacion: employee.numeroIdentificacion || '',
                    fechaIngreso: employee.fechaIngreso || '',
                    area: employee.area || ''
                })
                setMetadata({
                    correoElectronico: employee.correoElectronico || '',
                    estado: employee.estado || 'Activo',
                    fechaRegistro: employee.fechaRegistro || '',
                    fechaEdicion: employee.fechaEdicion || ''
                })
            } catch (error) {
                console.error('Error loading employee:', error)
                toast.error('Error al cargar los datos del empleado')
                navigate('/')
            } finally {
                setLoadingData(false)
            }
        }
        loadEmployee()
    }, [id, isEditing, navigate])

    /**
     * Valida un campo individual
     */
    const validateField = (name, value) => {
        let error = ''

        switch (name) {
            case 'primerApellido':
            case 'segundoApellido':
            case 'primerNombre':
                if (!value) {
                    error = 'Este campo es requerido'
                } else if (!/^[A-Z]+$/.test(value)) {
                    error = 'Solo permite letras A-Z mayúscula, sin acentos ni Ñ'
                } else if (value.length > 20) {
                    error = 'Máximo 20 caracteres'
                }
                break

            case 'otrosNombres':
                if (value && !/^[A-Z ]*$/.test(value)) {
                    error = 'Solo permite letras A-Z mayúscula y espacios, sin acentos ni Ñ'
                } else if (value && value.length > 50) {
                    error = 'Máximo 50 caracteres'
                }
                break

            case 'paisEmpleo':
            case 'tipoIdentificacion':
            case 'area':
                if (!value) {
                    error = 'Este campo es requerido'
                }
                break

            case 'numeroIdentificacion':
                if (!value) {
                    error = 'Este campo es requerido'
                } else if (!/^[a-zA-Z0-9-]+$/.test(value)) {
                    error = 'Solo permite caracteres alfanuméricos y guión'
                } else if (value.length > 20) {
                    error = 'Máximo 20 caracteres'
                }
                break

            case 'fechaIngreso':
                if (!value) {
                    error = 'Este campo es requerido'
                } else {
                    const fecha = new Date(value)
                    const today = new Date()
                    today.setHours(0, 0, 0, 0)

                    const oneMonthAgo = new Date()
                    oneMonthAgo.setMonth(oneMonthAgo.getMonth() - 1)
                    oneMonthAgo.setHours(0, 0, 0, 0)

                    if (fecha > today) {
                        error = 'La fecha no puede ser mayor a la fecha actual'
                    } else if (fecha < oneMonthAgo) {
                        error = 'La fecha no puede ser menor a un mes antes de la fecha actual'
                    }
                }
                break

            default:
                break
        }

        return error
    }

    /**
     * Maneja cambios en los campos del formulario
     */
    const handleChange = (e) => {
        const { name, value } = e.target
        let processedValue = value

        // Convertir a mayúsculas para campos de nombre
        if (['primerApellido', 'segundoApellido', 'primerNombre', 'otrosNombres'].includes(name)) {
            processedValue = value.toUpperCase()
        }

        setFormData(prev => ({ ...prev, [name]: processedValue }))

        // Validar en tiempo real
        const error = validateField(name, processedValue)
        setErrors(prev => ({ ...prev, [name]: error }))
    }

    /**
     * Valida todo el formulario
     */
    const validateForm = () => {
        const newErrors = {}
        let isValid = true

        Object.keys(formData).forEach(field => {
            const error = validateField(field, formData[field])
            if (error) {
                newErrors[field] = error
                isValid = false
            }
        })

        setErrors(newErrors)
        return isValid
    }

    /**
     * Maneja el envío del formulario
     */
    const handleSubmit = async (e) => {
        e.preventDefault()

        if (!validateForm()) {
            toast.error('Por favor, corrija los errores en el formulario')
            return
        }

        setLoading(true)

        try {
            if (isEditing) {
                await employeeApi.updateEmployee(id, formData)
                toast.success('Empleado actualizado correctamente')
            } else {
                await employeeApi.createEmployee(formData)
                toast.success('Empleado registrado correctamente')
            }
            navigate('/')
        } catch (error) {
            console.error('Error saving employee:', error)

            // Manejar errores de validación del servidor
            if (error.response?.data?.fieldErrors) {
                const serverErrors = {}
                error.response.data.fieldErrors.forEach(fe => {
                    serverErrors[fe.field] = fe.message
                })
                setErrors(serverErrors)
                toast.error('Por favor, corrija los errores en el formulario')
            } else if (error.response?.data?.message) {
                toast.error(error.response.data.message)
            } else {
                toast.error('Error al guardar el empleado')
            }
        } finally {
            setLoading(false)
        }
    }

    /**
     * Calcula las fechas límite para el campo de fecha
     */
    const getDateLimits = () => {
        const today = new Date()
        const oneMonthAgo = new Date()
        oneMonthAgo.setMonth(oneMonthAgo.getMonth() - 1)

        return {
            max: today.toISOString().split('T')[0],
            min: oneMonthAgo.toISOString().split('T')[0]
        }
    }

    const dateLimits = getDateLimits()

    if (loadingData) {
        return (
            <div className="card">
                <div className="loading">
                    <div className="loading-spinner"></div>
                    <p className="loading-text">Cargando datos del empleado...</p>
                </div>
            </div>
        )
    }

    return (
        <div className="card">
            <div className="card-header">
                <div>
                    <h1 className="card-title">
                        {isEditing ? 'Editar Empleado' : 'Registrar Empleado'}
                    </h1>
                    <p className="card-subtitle">
                        {isEditing
                            ? 'Modifique los datos del empleado según sea necesario'
                            : 'Complete el formulario para registrar un nuevo empleado'}
                    </p>
                </div>
            </div>

            <form onSubmit={handleSubmit}>
                <div className="form-grid">
                    {/* Primer Apellido */}
                    <div className="form-group">
                        <label className="form-label required">Primer Apellido</label>
                        <input
                            type="text"
                            name="primerApellido"
                            className={`form-input ${errors.primerApellido ? 'error' : ''}`}
                            value={formData.primerApellido}
                            onChange={handleChange}
                            placeholder="Ej: PEREZ"
                            maxLength={20}
                        />
                        {errors.primerApellido && <p className="form-error">{errors.primerApellido}</p>}
                        <p className="form-hint">Solo letras A-Z, máximo 20 caracteres</p>
                    </div>

                    {/* Segundo Apellido */}
                    <div className="form-group">
                        <label className="form-label required">Segundo Apellido</label>
                        <input
                            type="text"
                            name="segundoApellido"
                            className={`form-input ${errors.segundoApellido ? 'error' : ''}`}
                            value={formData.segundoApellido}
                            onChange={handleChange}
                            placeholder="Ej: MONTOYA"
                            maxLength={20}
                        />
                        {errors.segundoApellido && <p className="form-error">{errors.segundoApellido}</p>}
                        <p className="form-hint">Solo letras A-Z, máximo 20 caracteres</p>
                    </div>

                    {/* Primer Nombre */}
                    <div className="form-group">
                        <label className="form-label required">Primer Nombre</label>
                        <input
                            type="text"
                            name="primerNombre"
                            className={`form-input ${errors.primerNombre ? 'error' : ''}`}
                            value={formData.primerNombre}
                            onChange={handleChange}
                            placeholder="Ej: JUAN"
                            maxLength={20}
                        />
                        {errors.primerNombre && <p className="form-error">{errors.primerNombre}</p>}
                        <p className="form-hint">Solo letras A-Z, máximo 20 caracteres</p>
                    </div>

                    {/* Otros Nombres */}
                    <div className="form-group">
                        <label className="form-label">Otros Nombres</label>
                        <input
                            type="text"
                            name="otrosNombres"
                            className={`form-input ${errors.otrosNombres ? 'error' : ''}`}
                            value={formData.otrosNombres}
                            onChange={handleChange}
                            placeholder="Ej: CARLOS ANDRES"
                            maxLength={50}
                        />
                        {errors.otrosNombres && <p className="form-error">{errors.otrosNombres}</p>}
                        <p className="form-hint">Opcional, letras A-Z y espacios, máximo 50 caracteres</p>
                    </div>

                    {/* País del Empleo */}
                    <div className="form-group">
                        <label className="form-label required">País del Empleo</label>
                        <select
                            name="paisEmpleo"
                            className={`form-select ${errors.paisEmpleo ? 'error' : ''}`}
                            value={formData.paisEmpleo}
                            onChange={handleChange}
                        >
                            <option value="">Seleccione un país</option>
                            {options.paises.map(pais => (
                                <option key={pais.value} value={pais.value}>{pais.label}</option>
                            ))}
                        </select>
                        {errors.paisEmpleo && <p className="form-error">{errors.paisEmpleo}</p>}
                    </div>

                    {/* Tipo de Identificación */}
                    <div className="form-group">
                        <label className="form-label required">Tipo de Identificación</label>
                        <select
                            name="tipoIdentificacion"
                            className={`form-select ${errors.tipoIdentificacion ? 'error' : ''}`}
                            value={formData.tipoIdentificacion}
                            onChange={handleChange}
                        >
                            <option value="">Seleccione un tipo</option>
                            {options.tiposIdentificacion.map(tipo => (
                                <option key={tipo.value} value={tipo.value}>{tipo.label}</option>
                            ))}
                        </select>
                        {errors.tipoIdentificacion && <p className="form-error">{errors.tipoIdentificacion}</p>}
                    </div>

                    {/* Número de Identificación */}
                    <div className="form-group">
                        <label className="form-label required">Número de Identificación</label>
                        <input
                            type="text"
                            name="numeroIdentificacion"
                            className={`form-input ${errors.numeroIdentificacion ? 'error' : ''}`}
                            value={formData.numeroIdentificacion}
                            onChange={handleChange}
                            placeholder="Ej: 123456789"
                            maxLength={20}
                        />
                        {errors.numeroIdentificacion && <p className="form-error">{errors.numeroIdentificacion}</p>}
                        <p className="form-hint">Alfanumérico y guión, máximo 20 caracteres</p>
                    </div>

                    {/* Fecha de Ingreso */}
                    <div className="form-group">
                        <label className="form-label required">Fecha de Ingreso</label>
                        <input
                            type="date"
                            name="fechaIngreso"
                            className={`form-input ${errors.fechaIngreso ? 'error' : ''}`}
                            value={formData.fechaIngreso}
                            onChange={handleChange}
                            min={dateLimits.min}
                            max={dateLimits.max}
                        />
                        {errors.fechaIngreso && <p className="form-error">{errors.fechaIngreso}</p>}
                        <p className="form-hint">No mayor a hoy, no menor a un mes atrás</p>
                    </div>

                    {/* Área */}
                    <div className="form-group">
                        <label className="form-label required">Área</label>
                        <select
                            name="area"
                            className={`form-select ${errors.area ? 'error' : ''}`}
                            value={formData.area}
                            onChange={handleChange}
                        >
                            <option value="">Seleccione un área</option>
                            {options.areas.map(area => (
                                <option key={area.value} value={area.value}>{area.label}</option>
                            ))}
                        </select>
                        {errors.area && <p className="form-error">{errors.area}</p>}
                    </div>

                    {/* Estado */}
                    <div className="form-group">
                        <label className="form-label">Estado</label>
                        <input
                            type="text"
                            className="form-input"
                            value={metadata.estado}
                            disabled
                        />
                        <p className="form-hint">Siempre es Activo, no editable</p>
                    </div>
                </div>

                {/* Correo Electrónico (solo en edición) */}
                {isEditing && metadata.correoElectronico && (
                    <div className="form-group" style={{ marginTop: 'var(--space-6)' }}>
                        <label className="form-label">Correo Electrónico (generado automáticamente)</label>
                        <div className="email-display">
                            <span className="email-display-icon">📧</span>
                            <span className="email-display-text">{metadata.correoElectronico}</span>
                        </div>
                        <p className="form-hint">
                            Se regenerará automáticamente si cambian los nombres o apellidos
                        </p>
                    </div>
                )}

                {/* Fechas de registro/edición (solo en edición) */}
                {isEditing && (
                    <div className="form-grid" style={{ marginTop: 'var(--space-6)' }}>
                        <div className="form-group">
                            <label className="form-label">Fecha de Registro</label>
                            <input
                                type="text"
                                className="form-input"
                                value={metadata.fechaRegistro || '-'}
                                disabled
                            />
                        </div>
                        {metadata.fechaEdicion && (
                            <div className="form-group">
                                <label className="form-label">Fecha de Última Edición</label>
                                <input
                                    type="text"
                                    className="form-input"
                                    value={metadata.fechaEdicion}
                                    disabled
                                />
                            </div>
                        )}
                    </div>
                )}

                {/* Acciones del formulario */}
                <div className="form-actions">
                    <Link to="/" className="btn btn-secondary">
                        Cancelar
                    </Link>
                    <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
                        {loading ? (
                            <>
                                <span className="loading-spinner" style={{ width: 20, height: 20 }}></span>
                                <span>Guardando...</span>
                            </>
                        ) : (
                            <>
                                <span>💾</span>
                                <span>{isEditing ? 'Actualizar Empleado' : 'Registrar Empleado'}</span>
                            </>
                        )}
                    </button>
                </div>
            </form>
        </div>
    )
}

export default EmployeeForm
