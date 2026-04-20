import React from 'react';
import { BrowserRouter, Routes, Route, Navigate, Link, useNavigate } from 'react-router-dom';
import DefectImpactPage from './pages/DefectImpactPage';
import ScenarioPage from './pages/ScenarioPage';
import PhotoUpload from "./components/PhotoUpload";
import CarAnalysisForm from "./components/CarAnalysisForm";
import CarPrice from "./components/CarPrice";
import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';

// 1. Sukuriame Navbar komponentą atskirai, kad galėtume naudoti useNavigate()
function Navbar() {
    const navigate = useNavigate();

    const startNewAnalysis = (e) => {
        e.preventDefault(); // Sustabdome naršyklės bandymą tiesiogiai krauti puslapį

        // Išvalome senos analizės duomenis iš naršyklės atminties
        localStorage.removeItem('savedScenarios');
        localStorage.removeItem('lastRequestId');

        // Naviguojame į pradžią
        navigate('/analysis');

        // Perkrauname puslapį, kad visi React "state" būtų švarūs
        window.location.reload();
    };

    return (
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark px-4">
            <Link className="navbar-brand" to="/analysis">MotorMasters</Link>

            <div className="navbar-nav">
                {/* Naudojame <a> su onClick, kad išvalytume istoriją */}
                <a href="/analysis" className="nav-item nav-link" onClick={startNewAnalysis}>
                    Nauja Analizė
                </a>
                <Link className="nav-item nav-link" to="/defects">Defektų Poveikis</Link>
                <Link className="nav-item nav-link" to="/scenarios">ROI Scenarijai</Link>
            </div>
        </nav>
    );
}

// 2. Pagrindinis App komponentas
function App() {
    return (
        <BrowserRouter>
            {/* Navbar privalo būti BrowserRouter viduje */}
            <Navbar />

            <div className="container mt-3">
                <Routes>
                    <Route path="/analysis" element={<CarAnalysisForm />} />
                    <Route path="/upload/:requestId" element={<PhotoUpload />} />
                    <Route path="/price/:requestId" element={<CarPrice />} />
                    <Route path="/defects" element={<DefectImpactPage />} />
                    <Route path="/scenarios" element={<ScenarioPage />} />

                    {/* Jei puslapis nerastas, nukreipiame į analizę */}
                    <Route path="*" element={<Navigate to="/analysis" />} />
                </Routes>
            </div>
        </BrowserRouter>
    );
}

export default App;