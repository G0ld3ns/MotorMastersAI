import React, { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import ScenarioForm from '../components/scenario/ScenarioForm';
import ScenarioCard from '../components/scenario/ScenarioCard';
import { getDefectImpact } from '../services/defectApi';
import { deleteScenario, getScenarios, getAiRecommendation } from '../services/scenarioApi';

export default function ScenarioPage() {
    const { requestId: routeRequestId } = useParams();
    const [scenarios, setScenarios] = useState([]);
    const [recommendation, setRecommendation] = useState(null);
    const [showHistory, setShowHistory] = useState(false);
    const [fetchedRevenue, setFetchedRevenue] = useState('');
    const [fetchedRepairCost, setFetchedRepairCost] = useState('');
    const [dataLoading, setDataLoading] = useState(true);
    const [recLoading, setRecLoading] = useState(false);

    const currentRequestId = routeRequestId || localStorage.getItem('lastRequestId');

    // 1. Užkrauname scenarijus iš DB
    const fetchScenarios = useCallback(async (id) => {
        const res = await getScenarios(id);
        setScenarios(res.data);
    }, []);

    // 2. Rankinis AI rekomendacijos iškvietimas (tik paspaudus mygtuką)
    const handleGenerateAiSelection = async () => {
        if (scenarios.length < 3) return;

        setRecLoading(true);
        const res = await getAiRecommendation(currentRequestId);
        setRecommendation(res.data);
        setRecLoading(false);
    };

    // 3. Pradiniai duomenys užkraunant puslapį
    const fetchData = useCallback(async (id) => {
        if (!id) return;
        setDataLoading(true);

        // Galime bandyti gauti jau esamą rekomendaciją iš DB, jei ji ten yra
        // (Tam tavo getAiRecommendation backend'e turėtų pirmiau patikrinti DB)

        const priceRes = await fetch(`http://localhost:8080/api/results/${id}`);
        const priceData = await priceRes.json();
        setFetchedRevenue(priceData.priceData?.estimatedPrice || '0');

        const defectRes = await getDefectImpact(id);
        setFetchedRepairCost(defectRes.data?.totalImpactEur || '');

        await fetchScenarios(id);
        setDataLoading(false);
    }, [fetchScenarios]);

    useEffect(() => {
        fetchData(currentRequestId);
    }, [currentRequestId, fetchData]);

    const handleResult = (newScenario) => {
        setScenarios(prev => [newScenario, ...prev]);
    };

    const handleDeleteScenario = async (id, index) => {
        if (!id) {
            setScenarios(prev => prev.filter((_, i) => i !== index));
            return;
        }
        if (window.confirm("Ar tikrai norite ištrinti šį skaičiavimą?")) {
            await deleteScenario(id);
            setScenarios(prev => prev.filter(s => s.id !== id));
            // Jei ištriname ir lieka mažiau nei 3, paslepiame seną rekomendaciją
            if (scenarios.length <= 3) setRecommendation(null);
        }
    };

    const displayedScenarios = showHistory ? scenarios : scenarios.slice(0, 5);

    return (
        <div className="container py-4">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2>ROI Scenarijų Analizė</h2>
                <button
                    className={`btn ${showHistory ? 'btn-secondary' : 'btn-outline-primary'}`}
                    onClick={() => setShowHistory(!showHistory)}
                >
                    {showHistory ? "Rodyti tik naujausius" : `Istorija (${scenarios.length})`}
                </button>
            </div>

            <div className="mb-5">
                {scenarios.length >= 3 ? (
                    !recommendation ? (
                        <div className="card border-0 shadow-sm text-center">
                            <div className="card-body p-5">
                                <div className="mb-3">
                                    <i className="bi bi-robot fs-1 text-primary"></i>
                                </div>
                                <h4 className="fw-bold">Paruošta 3 ar daugiau scenarijų!</h4>
                                <p className="text-muted mx-auto" style={{ maxWidth: '400px' }}>
                                    Dabar galite gauti dirbtinio intelekto pagrįstą galutinį verdiktą.
                                </p>
                                <button
                                    className="btn btn-primary btn-lg shadow-sm mt-2"
                                    onClick={handleGenerateAiSelection}
                                    disabled={recLoading}
                                >
                                    {recLoading ? (
                                        <><span className="spinner-border spinner-border-sm me-2"></span>Analizuojama...</>
                                    ) : "Generuoti AI rekomendaciją"}
                                </button>
                            </div>
                        </div>
                    ) : (
                        <div className="card border-0 shadow-sm animate__animated animate__fadeIn overflow-hidden text-start">
                            <div className="card-header border-0 px-4 pt-4 pb-3" style={{ background: 'var(--bs-body-bg)' }}>
            <span style={{ fontSize: '10px', textTransform: 'uppercase', letterSpacing: '0.1em', color: '#185FA5', fontWeight: 500 }}>
                AI verdiktas
            </span>
                                <h3 className="fw-bold text-uppercase text-dark mb-0 mt-2">
                                    {recommendation.recommendation.replace(/_/g, ' ')}
                                </h3>
                            </div>

                            <div className="card-body p-4 d-flex flex-column" style={{ background: 'var(--bs-body-bg)' }}>
                                <p className="text-uppercase fw-semibold text-secondary mb-3" style={{ fontSize: '11px', letterSpacing: '0.08em' }}>
                                    Priežastys
                                </p>

                                <ul className="list-unstyled mb-0">
                                    {recommendation.reasons?.map((reason, idx) => (
                                        <li
                                            key={idx}
                                            className="d-flex align-items-start py-2"
                                            style={{ borderBottom: idx < recommendation.reasons.length - 1 ? '1px solid #f0f0f0' : 'none' }}
                                        >
                                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#1D9E75" strokeWidth="2.5" style={{ flexShrink: 0, marginTop: '2px', marginRight: '10px' }}>
                                                <path d="M20 6L9 17l-5-5"/>
                                            </svg>
                                            <span className="text-dark fw-medium" style={{ fontSize: '13px', lineHeight: '1.5' }}>
                            {reason}
                        </span>
                                        </li>
                                    ))}
                                </ul>

                                <div className="d-flex mt-3 pt-3 border-top">
                                    <button
                                        className="btn btn-link btn-sm text-decoration-none p-0 ms-auto"
                                        style={{ color: '#185FA5', fontSize: '12px' }}
                                        onClick={handleGenerateAiSelection}
                                        disabled={recLoading}
                                    >
                                        <i className="bi bi-arrow-clockwise me-1"></i> Pergeneruoti analizę
                                    </button>
                                </div>
                            </div>
                        </div>
                    )
                ) : (
                    <div className="alert alert-secondary">
                        Sukurkite bent <strong>3 scenarijus</strong> (SELL AS IS, REPAIR, EXPORT), kad atrakintumėte AI analizę.
                    </div>
                )}
            </div>

            <hr className="my-5" />

            {dataLoading ? (
                <div className="alert alert-info text-center shadow-sm">
                    Kraunami pradiniai duomenys...
                </div>
            ) : (
                <ScenarioForm
                    onResult={handleResult}
                    initialRevenue={fetchedRevenue}
                    initialRepairCost={fetchedRepairCost}
                    requestId={currentRequestId}
                />
            )}

            <div className="mt-5 text-start">
                <h4 className="mb-4 fw-bold">Atliktų skaičiavimų sąrašas</h4>
                {displayedScenarios.length > 0 ? (
                    displayedScenarios.map((s, index) => (
                        <ScenarioCard
                            key={s.id || `temp-${index}`}
                            scenario={s}
                            onDelete={() => handleDeleteScenario(s.id, index)}
                        />
                    ))
                ) : (
                    <p className="text-muted fst-italic">Nėra jokių įrašų.</p>
                )}
            </div>
        </div>
    );
}