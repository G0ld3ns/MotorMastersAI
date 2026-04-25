import React, { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import ScenarioForm from '../components/scenario/ScenarioForm';
import ScenarioCard from '../components/scenario/ScenarioCard';
import { getDefectImpact } from '../services/defectApi';
import { deleteScenario, getScenarios } from '../services/scenarioApi';

export default function ScenarioPage() {
    const { requestId: routeRequestId } = useParams();
    const [scenarios, setScenarios] = useState([]);
    const [showHistory, setShowHistory] = useState(false);
    const [fetchedRevenue, setFetchedRevenue] = useState('');
    const [fetchedRepairCost, setFetchedRepairCost] = useState('');
    const [dataLoading, setDataLoading] = useState(true);

    // 1. Funkcija duomenims iš DB surinkti
    const fetchData = useCallback(async (id) => {
        if (!id) return;
        setDataLoading(true);
        try {
            // A. Gauname pradinius skaičius formos užpildymui (iš analizės rezultatų)
            const priceRes = await fetch(`http://localhost:8080/api/results/${id}`);
            if (priceRes.ok) {
                const priceData = await priceRes.json();
                setFetchedRevenue(priceData.priceData?.estimatedPrice || '0');
            }
            const defectRes = await getDefectImpact(id);
            setFetchedRepairCost(defectRes.data?.totalImpactEur || '');

            // B. Gauname visus išsaugotus scenarijus iš DB lentelės pagal request_id
            const savedScenariosRes = await getScenarios(id);
            if (savedScenariosRes && savedScenariosRes.data) {
                setScenarios(savedScenariosRes.data);
            }
        } catch (err) {
            console.error("Klaida užkraunant duomenis iš DB:", err);
        } finally {
            setDataLoading(false);
        }
    }, []);

    // 2. Efektas, kuris suveikia užkrovus puslapį arba pasikeitus ID (F5 apsauga)
    useEffect(() => {
        const currentId = routeRequestId || localStorage.getItem('lastRequestId');

        if (currentId) {
            localStorage.setItem('lastRequestId', currentId);
            fetchData(currentId);
        } else {
            setDataLoading(false);
        }
    }, [fetchData, routeRequestId]);

    // 3. Naujo scenarijaus pridėjimas (po sėkmingo išsaugojimo formoje)
    const handleResult = (newScenario) => {
        setScenarios(prev => [...prev, newScenario]);
        setShowHistory(false); // Rodome naujausią rezultatą
    };

    // 4. Scenarijaus trynimas
    const handleDeleteScenario = async (id, indexInState) => {
        if (window.confirm("Ar tikrai norite ištrinti šį skaičiavimą?")) {
            try {
                if (id) {
                    await deleteScenario(id);
                }
                setScenarios(prev => prev.filter((_, index) => index !== indexInState));
            } catch (err) {
                console.error("Trynimo klaida:", err);
                alert("Nepavyko ištrinti iš duomenų bazės");
            }
        }
    };

    const clearHistory = () => {
        if (window.confirm("Ar tikrai norite išvalyti visą matomą istoriją?")) {
            setScenarios([]);
            // Pastaba: čia galėtum pridėti API kviestį trinti viską iš DB pagal requestId, jei reikia
        }
    };

    // Filtravimo logika: arba visi (atvirkštine tvarka), arba tik paskutinis
    const displayedScenarios = showHistory
        ? [...scenarios].reverse()
        : (scenarios.length > 0 ? [scenarios[scenarios.length - 1]] : []);

    return (
        <div className="container mt-4 text-start">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h4>ROI scenarijų skaičiavimas</h4>
                <div>
                    {/* Mygtukas rodomas visada, kai yra bent vienas įrašas DB/būsenoje */}
                    {scenarios.length > 0 && (
                        <button
                            className={`btn btn-sm me-2 ${showHistory ? 'btn-primary' : 'btn-outline-primary'}`}
                            onClick={() => setShowHistory(!showHistory)}
                        >
                            {showHistory
                                ? 'Rodyti tik naujausią'
                                : `Istorija${scenarios.length > 1 ? ` (${scenarios.length})` : ''}`
                            }
                        </button>
                    )}
                    {scenarios.length > 0 && (
                        <button className="btn btn-outline-danger btn-sm" onClick={clearHistory}>
                            Išvalyti
                        </button>
                    )}
                </div>
            </div>

            {dataLoading ? (
                <div className="alert alert-info text-center">
                    <div className="spinner-border spinner-border-sm me-2" role="status"></div>
                    Kraunami duomenys iš duomenų bazės...
                </div>
            ) : (
                <ScenarioForm
                    onResult={handleResult}
                    initialRevenue={fetchedRevenue}
                    initialRepairCost={fetchedRepairCost}
                    requestId={routeRequestId || localStorage.getItem('lastRequestId')}
                />
            )}

            <div className="mt-4">
                {displayedScenarios.length === 0 ? (
                    !dataLoading && <div className="alert alert-info text-center">Scenarijų nerasta</div>
                ) : (
                    displayedScenarios.map((s) => {
                        // Surandame tikrąjį indeksą pagrindiniame masyve trynimui
                        const originalIndex = scenarios.findIndex(item => item === s);
                        return (
                            <ScenarioCard
                                key={s.id || `db-${originalIndex}`}
                                scenario={s}
                                onDelete={() => handleDeleteScenario(s.id, originalIndex)}
                            />
                        );
                    })
                )}
            </div>
        </div>
    );
}