import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import DefectImpactCard from './DefectImpactCard';
import { getDefectImpact } from '../services/defectApi';

export default function DefectImpactList() {
    const { requestId: routeRequestId } = useParams();
    const [requestId, setRequestId] = useState(
        () => routeRequestId
            || new URLSearchParams(window.location.search).get('requestId')
            || localStorage.getItem('lastRequestId')
            || ''
    );
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const fetchData = async (id) => {
        if (!id) return;
        setLoading(true);
        setError(null);
        try {
            const res = await getDefectImpact(id);
            localStorage.setItem('lastRequestId', id);
            setData(res.data);
        } catch (err) {
            console.error(err);
            setError('Nepavyko gauti duomenų. Patikrinkite užklausos ID.');
            setData(null);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const id = routeRequestId
            || new URLSearchParams(window.location.search).get('requestId')
            || localStorage.getItem('lastRequestId');

        if (id) {
            setRequestId(id);
            fetchData(id);
        }
    }, [routeRequestId]);

    const handleFetch = (e) => {
        e.preventDefault();
        fetchData(requestId);
    };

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
                <button className="btn btn-primary" type="submit" disabled={loading || !requestId}>
                    {loading ? 'Kraunama...' : 'Rodyti ataskaitą'}
                </button>
            </form>

            {!data && requestId && !loading && (
                <div className="alert alert-info">
                    Gemini analizė vyksta fone (~15–30 sek.). Spausk <strong>Rodyti ataskaitą</strong> kai bus paruošta.
                </div>
            )}

            {error && <div className="alert alert-danger shadow-sm">{error}</div>}

            {loading && (
                <div className="text-center my-5">
                    <div className="spinner-border text-primary" role="status"></div>
                    <p className="mt-2">Kraunama...</p>
                </div>
            )}

            {data && (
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
                                        <span className="h5 text-danger fw-bold mb-0">-{data.totalImpactEur} €</span>
                                    </div>
                                    <div className="d-flex justify-content-between align-items-center">
                                        <span className="h6 mb-0">Procentinė įtaka:</span>
                                        <span className="h5 text-danger fw-bold mb-0">-{data.totalImpactPct}%</span>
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
