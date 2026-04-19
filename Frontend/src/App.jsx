import { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate, Link } from 'react-router-dom'; // Pridėtas Link
import DefectImpactPage from './pages/DefectImpactPage';
import PhotoUpload from "./components/PhotoUpload";
import CarAnalysisForm from "./components/CarAnalysisForm";
import CarPrice from "./components/CarPrice";
import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';

function App() {
    return (
        <BrowserRouter>
            {/* Atnaujintas Navbar */}
            <nav className="navbar navbar-expand-lg navbar-dark bg-dark px-4">
                <Link className="navbar-brand" to="/analysis">MotorMasters</Link>

                <div className="navbar-nav">
                    <Link className="nav-item nav-link" to="/analysis">Nauja Analizė</Link>
                    <Link className="nav-item nav-link" to="/defects">Defektų Poveikis</Link>
                </div>
            </nav>

            <div className="container mt-3"> {/* Pridėjau konteinerį, kad turinys nebūtų prilipęs prie kraštų */}
                <Routes>
                    <Route path="/analysis" element={<CarAnalysisForm />} />
                    <Route path="/upload/:requestId" element={<PhotoUpload />} />
                    <Route path="/price/:requestId" element={<CarPrice />} />

                    {/* Tavo naujas maršrutas */}
                    <Route path="/defects" element={<DefectImpactPage />} />

                    <Route path="*" element={<Navigate to="/analysis" />} />
                </Routes>
            </div>
        </BrowserRouter>
    );
}

export default App;