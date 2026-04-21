import React, { useState, useEffect, useRef } from 'react';
import { useSearchParams } from 'react-router-dom';
import DefectImpactCard from './DefectImpactCard';
import { getDefectImpact } from '../services/defectApi';

const POLL_INTERVAL_MS = 4000;
const POLL_TIMEOUT_MS = 90000;

export default function DefectImpactList() {
    const [searchParams] = useSearchParams();
    const [requestId, setRequestId] = useState('');
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [polling, setPolling] = useState(false);
    const [secondsWaited, setSecondsWaited] = useState(0);

    const pollTimer = useRef(null);
    const pollStarted = useRef(null);
    const secondsTimer = useRef(null);

    useEffect(() => {
        const urlRequestId = searchParams.get('requestId');
        const storedRequestId = localStorage.getItem('lastRequestId');
        const idToUse = urlRequestId || storedRequestId;

        if (idToUse) {
            setRequestId(idToUse);
            startPolling(idToUse);
        }

        return () => stopPolling();
    }, [searchParams]);

    const stopPolling = () => {
        clearInterval(pollTimer.current);
        clearInterval(secondsTimer.current);
        pollTimer.current = null;
        secondsTimer.current = null;
        setPolling(false);
    };

    const startPolling = (id) => {
        if (!id) return;
        stopPolling();
        setSecondsWaited(0);
        setPolling(true);
        pollStarted.current = Date.now();

        // tick seconds counter for UX
        secondsTimer.current = setInterval(() => {
            setSecondsWaited(s => s + 1);
        }, 1000);

        const doFetch = async () => {
            try {
                const res = await getDefectImpact(id);
                const result = res.data;
                setData(result);
                setError(null);
                localStorage.setItem('lastRequestId', id);

                if (result.defects && result.defects.length > 0) {
                    stopPolling();
                    setLoading(false);
                } else if (Date.now() - pollStarted.current >= POLL_TIMEOUT_MS) {
                    stopPolling();
                    setLoading(false);
                }
            } catch (err) {
                console.error(err);
                setError('Nepavyko gauti duomenų. Patikrinkite užklausos ID.');
                setData(null);
                stopPolling();
                setLoading(false);
            }
        };

        setLoading(true);
        doFetch();
        pollTimer.current = setInterval(doFetch, POLL_INTERVAL_MS);
    };

    const handleFetch = (e) => {
        e.preventDefault();
        startPolling(requestId);
    };

    const isAnalyzing = polling && (!data || data.defects.length === 0);

    return (
        <div className="container mt-4">
            <h4 className="mb-4 text-primary">Defektų įtaka kainai</h4>

            <form onSubmit={handleFetch} className="input-group mb-4 shadow-sm">
                <input
                    type="text"
                    className="form-control"
                    placeholder="Įveskite užklausos ID (pvz. UUID)"
                    value={requestId}
                    onChange={e => setRequestId(e.target.value)}
                />
                <button
                    className="btn btn-primary"
                    type="submit"
                    disabled={loading || !requestId}
                >
                    {loading ? 'Kraunama...' : 'Rodyti ataskaitą'}
                </button>
            </form>

            {error && <div className="alert alert-danger shadow-sm">{error}</div>}

            {isAnalyzing && (
                <div className="text-center my-5">
                    <div className="spinner-border text-primary" role="status"></div>
                    <p className="mt-2 text-muted">
                        Gemini analizuoja defektus... ({secondsWaited}s)
                    </p>
                    <p className="text-muted small">Tai gali užtrukti iki 30 sekundžių</p>
                </div>
            )}

            {data && !isAnalyzing && (
                <div className="animate-in">
                    {data.defects.length === 0 ? (
                        <div className="alert alert-info">Defektų nerasta. Automobilis atrodo tvarkingas!</div>
                    ) : (
                        <>
                            <div className="row">
                                {data.defects.map((defect, index) => (
                                    <div className="col-12 mb-3" key={index}>
                                        <DefectImpactCard defect={defect} />
                                    </div>
                                ))}
                            </div>

                            <div className="card mt-4 border-danger shadow">
                                <div className="card-header bg-danger text-white">
                                    <h5 className="mb-0">Bendra defektų įtaka</h5>
                                </div>
                                <div className="card-body">
                                    <div className="d-flex justify-content-between align-items-center mb-2">
                                        <span className="h6 mb-0">Sumažėjimas eurais:</span>
                                        <span className="h5 text-danger fw-bold mb-0">
                                            -{data.totalImpactEur} €
                                        </span>
                                    </div>
                                    <div className="d-flex justify-content-between align-items-center">
                                        <span className="h6 mb-0">Procentinė įtaka:</span>
                                        <span className="h5 text-danger fw-bold mb-0">
                                            -{data.totalImpactPct}%
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </>
                    )}
                </div>
            )}
        </div>
    );
}
