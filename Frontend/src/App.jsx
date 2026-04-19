import { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import DefectImpactPage from './pages/DefectImpactPage';
import PhotoUpload from "./components/PhotoUpload";
import CarAnalysisForm from "./components/CarAnalysisForm";
import CarPrice from "./components/CarPrice";
import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';

function App() {
    return (
        <BrowserRouter>
            <nav className="navbar navbar-dark bg-dark">
                <span className="navbar-brand">MotorMasters</span>
            </nav>

            <Routes>
                <Route path="/analysis" element={<CarAnalysisForm />} />
                <Route path="/upload/:requestId" element={<PhotoUpload />} />
                <Route path="/price/:requestId" element={<CarPrice />} />

                {/* Tavo naujas maršrutas */}
                <Route path="/defects" element={<DefectImpactPage />} />

                <Route path="*" element={<Navigate to="/analysis" />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;