import { Routes, Route } from 'react-router-dom'
import { ToastContainer } from 'react-toastify'
import 'react-toastify/dist/ReactToastify.css'
import Navbar from './components/Navbar'
import EmployeeList from './pages/EmployeeList'
import EmployeeForm from './pages/EmployeeForm'

/**
 * Componente principal de la aplicación.
 * Configura las rutas y el layout general.
 */
function App() {
    return (
        <div className="app-container">
            <Navbar />
            <main className="main-content">
                <Routes>
                    <Route path="/" element={<EmployeeList />} />
                    <Route path="/registro" element={<EmployeeForm />} />
                    <Route path="/editar/:id" element={<EmployeeForm />} />
                </Routes>
            </main>
            <ToastContainer
                position="top-right"
                autoClose={4000}
                hideProgressBar={false}
                newestOnTop
                closeOnClick
                rtl={false}
                pauseOnFocusLoss
                draggable
                pauseOnHover
                theme="dark"
            />
        </div>
    )
}

export default App
