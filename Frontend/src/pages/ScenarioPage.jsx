import React, { useState } from 'react';
import ScenarioForm from '../components/scenario/ScenarioForm';
import ScenarioCard from '../components/scenario/ScenarioCard';
import { getScenarios } from '../services/scenarioApi';

export default function ScenarioPage() {
    const [scenarios, setScenarios] = useState([]);
    const [requestId, setRequestId] = useState('');
    const [loading, setLoading] = useState(false);

    const handleResult = (newScenario) => {
        setScenarios(prev => [...prev, newScenario]);
    };

    const handleFetch = async () => {
        if (!requestId) return;
        setLoading(true);
        try {
            const res = await getScenarios(requestId);
            setScenarios(res.data);
        } catch (err) {
            console.error(err);
        }
        setLoading(false);
    };

    return (
        <div className="container mt-4">
            <h4 className="mb-3">ROI scenarijų skaičiavimas</h4>

            <ScenarioForm onResult={handleResult} />

            <div className="input-group mb-4">
                <input className="form-control"
                       placeholder="Įveskite užklausos ID rezultatams gauti"
                       value={requestId}
                       onChange={e => setRequestId(e.target.value)}/>
                <button className="btn btn-outline-primary"
                        onClick={handleFetch} disabled={loading}>
                    {loading ? 'Kraunama...' : 'Gauti scenarijus'}
                </button>
            </div>

            {scenarios.length === 0 ? (
                <div className="alert alert-info">Scenarijų nerasta</div>
            ) : (
                scenarios.map((s, i) => <ScenarioCard key={i} scenario={s}/>)
            )}
        </div>
    );
}