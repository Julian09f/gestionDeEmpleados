/**
 * Componente de paginación.
 * Muestra controles de navegación para listas paginadas.
 */
function Pagination({ currentPage, totalPages, totalElements, onPageChange }) {
    const pages = []
    const maxVisiblePages = 5

    // Calcular rango de páginas a mostrar
    let startPage = Math.max(0, currentPage - Math.floor(maxVisiblePages / 2))
    let endPage = Math.min(totalPages - 1, startPage + maxVisiblePages - 1)

    if (endPage - startPage + 1 < maxVisiblePages) {
        startPage = Math.max(0, endPage - maxVisiblePages + 1)
    }

    for (let i = startPage; i <= endPage; i++) {
        pages.push(i)
    }

    if (totalPages <= 1) return null

    return (
        <div className="pagination">
            <button
                className="pagination-btn"
                onClick={() => onPageChange(0)}
                disabled={currentPage === 0}
                title="Primera página"
            >
                ««
            </button>
            <button
                className="pagination-btn"
                onClick={() => onPageChange(currentPage - 1)}
                disabled={currentPage === 0}
                title="Página anterior"
            >
                «
            </button>

            {startPage > 0 && (
                <>
                    <button className="pagination-btn" onClick={() => onPageChange(0)}>1</button>
                    {startPage > 1 && <span className="pagination-info">...</span>}
                </>
            )}

            {pages.map(page => (
                <button
                    key={page}
                    className={`pagination-btn ${currentPage === page ? 'active' : ''}`}
                    onClick={() => onPageChange(page)}
                >
                    {page + 1}
                </button>
            ))}

            {endPage < totalPages - 1 && (
                <>
                    {endPage < totalPages - 2 && <span className="pagination-info">...</span>}
                    <button className="pagination-btn" onClick={() => onPageChange(totalPages - 1)}>
                        {totalPages}
                    </button>
                </>
            )}

            <button
                className="pagination-btn"
                onClick={() => onPageChange(currentPage + 1)}
                disabled={currentPage >= totalPages - 1}
                title="Página siguiente"
            >
                »
            </button>
            <button
                className="pagination-btn"
                onClick={() => onPageChange(totalPages - 1)}
                disabled={currentPage >= totalPages - 1}
                title="Última página"
            >
                »»
            </button>

            <span className="pagination-info">
                {totalElements} empleado{totalElements !== 1 ? 's' : ''} en total
            </span>
        </div>
    )
}

export default Pagination
