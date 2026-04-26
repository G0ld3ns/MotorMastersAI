import React from 'react';

export default function ScenarioCard({ scenario, onDelete }) {
    const isIncomplete = scenario.status === 'INCOMPLETE';


    return (
        <div className={`card mb-3 shadow-sm ${isIncomplete ? 'border-warning' : 'border-success'}`}>
            <div className={`card-header ${isIncomplete ? 'bg-warning text-dark' : 'bg-success text-white'}`}>
                <div className="d-flex justify-content-between align-items-start">
                    <div>
                        <h5 className="mb-1">
                            {scenario.scenarioType === 'SELL_AS_IS' && "Parduoti dabar (As-Is)"}
                            {scenario.scenarioType === 'REPAIR_THEN_SELL' && "Remontuoti ir parduoti"}
                            {scenario.scenarioType === 'EXPORT' && "Eksportuoti"}
                        </h5>

                        <div className="d-flex flex-wrap gap-3 mt-1" style={{ fontSize: '0.8rem', opacity: '0.9' }}>
                            <span><strong>Sekimo kodas:</strong> {scenario.calculationId}</span>
                            {scenario.createdAt && (
                                <span>
                                    <strong>Data:</strong> {new Date(scenario.createdAt).toLocaleString('lt-LT')}
                                </span>
                            )}
                        </div>
                    </div>

                    <button
                        type="button"
                        className={`btn-close ${!isIncomplete ? 'btn-close-white' : ''}`}
                        onClick={onDelete}
                    ></button>
                </div>
            </div>

            <div className="card-body py-3">
                {isIncomplete ? (
                    <div className="alert alert-warning mb-0 text-start">
                        <strong>Nepilnas skaičiavimas</strong> – trūksta: {scenario.missingComponents?.join(', ')}
                    </div>
                ) : (
                    <div className="row align-items-center">
                        <div className="col-md-7 text-start">
                            <p className="mb-1 text-muted small uppercase">Išsamios detalės:</p>
                            <p className="mb-1"><strong>Pardavimo pajamos:</strong> {scenario.revenue?.toLocaleString()} €</p>
                            <p className="mb-1"><strong>Pirkimo kaina:</strong> {scenario.purchasePrice?.toLocaleString()} €</p>

                            {scenario.repairCost > 0 && (
                                <p className="mb-1"><strong>Remontas:</strong> {scenario.repairCost?.toLocaleString()} €</p>
                            )}

                            {scenario.logisticsCost > 0 && (
                                <p className="mb-1"><strong>Logistika:</strong> {scenario.logisticsCost?.toLocaleString()} €</p>
                            )}
                        </div>

                        <div className="col-md-5 text-end border-start">
                            <div className="mb-2">
                                <span className="text-muted small d-block">Apskaičiuotas ROI:</span>
                                <h3 className={`mb-0 ${scenario.roi >= 0 ? "text-success" : "text-danger"}`} style={{ fontWeight: '700' }}>
                                    {scenario.roi?.toFixed(1)} %
                                </h3>
                            </div>
                            <div>
                                <span className="text-muted small d-block">Grynasis pelnas:</span>
                                <h4 className="text-dark mb-0">
                                    {scenario.profit?.toLocaleString()} €
                                </h4>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}