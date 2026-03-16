import React from 'react';
import 'bootstrap/dist/css/bootstrap.min.css';
import ScenarioPage from './pages/ScenarioPage';

function App() {
    return (
        <div>
            <nav className="navbar navbar-dark bg-dark px-3">
                <span className="navbar-brand">MotorMasters AI</span>
            </nav>
            <ScenarioPage />
        </div>
    );
}

export default App;