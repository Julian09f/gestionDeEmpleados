import { Link } from 'react-router-dom'

/**
 * Componente de barra de navegación.
 * Muestra el logo/marca de Cidenet y acciones principales.
 */
function Navbar() {
    return (
        <nav className="navbar">
            <div className="navbar-content">
                <Link to="/" className="navbar-brand">
                    <div className="navbar-logo">C</div>
                    <div>
                        <div className="navbar-title">Cidenet</div>
                        <div className="navbar-subtitle">Gestión de Empleados</div>
                    </div>
                </Link>
                <div className="navbar-actions">
                    <Link to="/registro" className="btn btn-primary">
                        <span>+</span>
                        <span>Nuevo Empleado</span>
                    </Link>
                </div>
            </div>
        </nav>
    )
}

export default Navbar
