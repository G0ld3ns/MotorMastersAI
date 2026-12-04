import React from 'react';

export default function DefectImpactCard({ defect }) {
    return (
        <div className="card mb-3">
            <div className="card-body">
                <div className="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 className="card-title mb-1">{defect.type}</h6>
                        <span className={`badge ${
                            defect.severity === 'HIGH' ? 'bg-danger' :
                                defect.severity === 'MEDIUM' ? 'bg-warning text-dark' : 'bg-success'
                        }`}>
                            {defect.severity}
                        </span>
                        <span className="badge bg-secondary ms-2">{defect.source}</span>
                    </div>

                    <div className="text-end">
                        {defect.impactUnknown ? (
                            <span className="text-muted fst-italic">Impact unknown</span>
                        ) : (
                            <>
                                <div className="fw-bold text-danger">
                                    -{defect.priceImpactEur} €
                                </div>
                                <div className="text-muted small">
                                    -{defect.priceImpactPct} %
                                </div>
                            </>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}