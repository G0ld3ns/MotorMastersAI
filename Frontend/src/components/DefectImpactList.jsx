import React, { useState } from 'react';
import DefectImpactCard from './DefectImpactCard';
import { getDefectImpact } from '../services/defectApi';

export default function DefectImpactList() {
    const [requestId, setRequestId] = useState('');
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const handleFetch = async () => {
        if (!requestId) return;
        setLoading(true);
        setError(null);
        try {
            const res = await getDefectImpact(requestId);
            setData(res.data);
        } catch (err) {
            setError('Klaida gaunant duomenis');
        }
        setLoading(false);
    };

    return (
        <div className="container mt-4">
            <h4 className="mb-3">Defektų kainos įtaka</h4>

            <div className="input-group mb-4">
                <input
                    type="text"
                    className="form-control"
                    placeholder="Įveskite užklausos ID"
                    value={requestId}
                    onChange={e => setRequestId(e.target.value)}
                />
                <button
                    className="btn btn-primary"
                    onClick={handleFetch}
                    disabled={loading}
                >
                    {loading ? 'Kraunama...' : 'Rodyti'}
                </button>
            </div>

            {error && (
                <div className="alert alert-danger">{error}</div>
            )}

            {data && (
                <>
                    {data.defects.length === 0 ? (
                        <div className="alert alert-info">Defektų nerasta</div>
                    ) : (
                        <>
                            {data.defects.map((defect, index) => (
                                <DefectImpactCard key={index} defect={defect} />
                            ))}

                            <div className="card mt-3 border-danger">
                                <div className="card-body">
                                    <h5 className="card-title text-danger">
                                        Total defect impact
                                    </h5>
                                    <div className="d-flex justify-content-between">
                                        <span className="fw-bold">Bendra įtaka €:</span>
                                        <span className="text-danger fw-bold">
                      -{data.totalImpactEur} €
                    </span>
                                    </div>
                                    <div className="d-flex justify-content-between mt-1">
                                        <span className="fw-bold">Bendra įtaka %:</span>
                                        <span className="text-danger fw-bold">
                      -{data.totalImpactPct} %
                    </span>
                                    </div>
                                </div>
                            </div>
                        </>
                    )}
                </>
            )}
        </div>
    );
}