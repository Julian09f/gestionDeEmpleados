/**
 * Componente de modal de confirmación.
 * Usado principalmente para confirmar eliminación de empleados.
 */
function ConfirmModal({ isOpen, title, message, onConfirm, onCancel, confirmText = 'Sí', cancelText = 'No', variant = 'warning' }) {
    if (!isOpen) return null

    return (
        <div className="modal-overlay" onClick={onCancel}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
                <div className={`modal-icon ${variant}`}>
                    {variant === 'danger' ? '⚠️' : '❓'}
                </div>
                <h3 className="modal-title">{title}</h3>
                <p className="modal-message">{message}</p>
                <div className="modal-actions">
                    <button className="btn btn-secondary" onClick={onCancel}>
                        {cancelText}
                    </button>
                    <button
                        className={`btn ${variant === 'danger' ? 'btn-danger' : 'btn-primary'}`}
                        onClick={onConfirm}
                    >
                        {confirmText}
                    </button>
                </div>
            </div>
        </div>
    )
}

export default ConfirmModal
