import React, { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import ScenarioForm from '../components/scenario/ScenarioForm';
import ScenarioCard from '../components/scenario/ScenarioCard';
import { getDefectImpact } from '../services/defectApi';
import { deleteScenario } from '../services/scenarioApi';

export default function ScenarioPage() {
    const { requestId: routeRequestId } = useParams();
    const [scenarios, setScenarios] = useState([]);
    const [showHistory, setShowHistory] = useState(false);
    const [fetchedRevenue, setFetchedRevenue] = useState('');
    const [fetchedRepairCost, setFetchedRepairCost] = useState('');
    const [dataLoading, setDataLoading] = useState(true);

    // 1. Duomenų krovimo funkcija (naudojame useCallback, kad ESLint nemestų įspėjimų)
    const fetchData = useCallback(async (id) => {
        if (!id) return;
        setDataLoading(true);
        try {
            const priceRes = await fetch(`http://localhost:8080/api/results/${id}`);
            if (priceRes.ok) {
                const priceData = await priceRes.json();
                setFetchedRevenue(priceData.priceData?.estimatedPrice || '0');
            }
            const defectRes = await getDefectImpact(id);
            setFetchedRepairCost(defectRes.data?.totalImpactEur || '');
        } catch (err) {
            console.error("Klaida užkraunant pradinius duomenis:", err);
        } finally {
            setDataLoading(false);
        }
    }, []);

    // 2. Pirminis užkrovimas (F5 apsauga)
    useEffect(() => {
        const loadInitialData = async () => {
            const storedRequestId = routeRequestId || localStorage.getItem('lastRequestId');

            if (storedRequestId) {
                localStorage.setItem('lastRequestId', storedRequestId);
            }
            const savedScenarios = localStorage.getItem('savedScenarios');

            if (savedScenarios) {
                setScenarios(JSON.parse(savedScenarios));
            }

            if (storedRequestId) {
                await fetchData(storedRequestId);
            } else {
                setDataLoading(false);
            }
        };
        loadInitialData();
    }, [fetchData]);

    // 3. Sinchronizacija su localStorage (išsprendžia immutability įspėjimus)
    useEffect(() => {
        localStorage.setItem('savedScenarios', JSON.stringify(scenarios));
    }, [scenarios]);

    // 4. Naujo rezultato gavimas
    const handleResult = (newScenario) => {
        setScenarios(prev => [...prev, newScenario]);
        setShowHistory(false); // Automatiškai rodome tik naujausią
    };

    // 5. Trynimas iš DB ir ekrano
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
        if (window.confirm("Ar tikrai norite išvalyti visą istoriją?")) {
            setScenarios([]);
            localStorage.removeItem('savedScenarios');
        }
    };

    // Filtravimo logika: ką rodyti ekrane
    const displayedScenarios = showHistory
        ? [...scenarios].reverse()
        : (scenarios.length > 0 ? [scenarios[scenarios.length - 1]] : []);

    return (
        <div className="container mt-4 text-start">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h4>ROI scenarijų skaičiavimas</h4>
                <div>
                    {scenarios.length > 1 && (
                        <button
                            className={`btn btn-sm me-2 ${showHistory ? 'btn-primary' : 'btn-outline-primary'}`}
                            onClick={() => setShowHistory(!showHistory)}
                        >
                            {showHistory ? 'Rodyti tik naujausią' : `Istorija (${scenarios.length})`}
                        </button>
                    )}
                    {scenarios.length > 0 && (
                        <button className="btn btn-outline-danger btn-sm" onClick={clearHistory}>
                            Išvalyti
                        </button>
                    )}
                </div>
            </div>

            {/* dataLoading panaudojimas išsprendžia "unused var" klaidą */}
            {dataLoading ? (
                <div className="alert alert-info text-center">
                    <div className="spinner-border spinner-border-sm me-2" role="status"></div>
                    Kraunami duomenys iš analizės...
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
                        // Surandame tikrąjį indeksą pagrindiniame masyve trynimo funkcijai
                        const originalIndex = scenarios.findIndex(item => item === s);
                        return (
                            <ScenarioCard
                                key={s.id || `local-${originalIndex}`}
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