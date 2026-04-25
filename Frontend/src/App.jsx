import React from 'react';
import { BrowserRouter, Routes, Route, Navigate, Link, useNavigate } from 'react-router-dom';
import DefectImpactPage from './pages/DefectImpactPage';
import PhotoUpload from "./components/PhotoUpload";
import CarAnalysisForm from "./components/CarAnalysisForm";
import CarPrice from "./components/CarPrice";
import AnalysisHistory from './components/AnalysisHistory';
import ScenarioPage from './pages/ScenarioPage'; // <-- pridėtas

import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';

function Navbar() {
    const navigate = useNavigate();

    const startNewAnalysis = (e) => {
        e.preventDefault();

        localStorage.removeItem('savedScenarios');
        localStorage.removeItem('lastRequestId');

        navigate('/analysis');
        window.location.reload();
    };

    return (
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark px-4">
            <Link className="navbar-brand" to="/analysis">MotorMasters</Link>

            <div className="navbar-nav">
                <a href="/analysis" className="nav-item nav-link" onClick={startNewAnalysis}>
                    Nauja Analizė
                </a>
                <Link className="nav-item nav-link" to="/defects">Defektų Poveikis</Link>

                <Link className="nav-item nav-link" to="/scenarios">ROI Scenarijai</Link>

                <Link className="nav-item nav-link" to="/history">Istorija</Link>
            </div>
        </nav>
    );
}


function App() {
    return (
        <BrowserRouter>
            <Navbar />

            <div className="container mt-3">
                <Routes>
                    <Route path="/analysis" element={<CarAnalysisForm />} />
                    <Route path="/upload/:requestId" element={<PhotoUpload />} />
                    <Route path="/price/:requestId" element={<CarPrice />} />
                    <Route path="/defects" element={<DefectImpactPage />} />
                    <Route path="/defects/:requestId" element={<DefectImpactPage />} />
                    <Route path="/history" element={<AnalysisHistory />} />
                    <Route path="/scenarios" element={<ScenarioPage />} />
                    <Route path="/scenarios/:requestId" element={<ScenarioPage />} />
                    <Route path="*" element={<Navigate to="/analysis" />} />
                </Routes>
            </div>
        </BrowserRouter>
    );
}

export default App;