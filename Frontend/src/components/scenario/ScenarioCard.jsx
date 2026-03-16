import React from 'react';

export default function ScenarioCard({ scenario }) {
    const isIncomplete = scenario.status === 'INCOMPLETE';

    return (
        <div className={`card mb-3 ${isIncomplete ? 'border-warning' : 'border-success'}`}>
            <div className={`card-header ${isIncomplete ? 'bg-warning' : 'bg-success text-white'}`}>
                <h5 className="mb-0">{scenario.scenarioType}</h5>
            </div>
            <div className="card-body">
                {isIncomplete ? (
                    <div className="alert alert-warning mb-0">
                        <strong>Incomplete</strong> – trūksta: {scenario.missingComponents?.join(', ')}
                    </div>
                ) : (
                    <div className="row">
                        <div className="col-6">
                            <p className="mb-1"><strong>Pajamos:</strong> {scenario.revenue} €</p>
                            <p className="mb-1"><strong>Pirkimo kaina:</strong> {scenario.purchasePrice} €</p>
                            <p className="mb-1"><strong>Remonto sąnaudos:</strong> {scenario.repairCost} €</p>
                            {scenario.logisticsCost > 0 && (
                                <p className="mb-1"><strong>Logistika:</strong> {scenario.logisticsCost} €</p>
                            )}
                        </div>
                        <div className="col-6 text-end">
                            <h4 className="text-success">ROI: {scenario.roi} %</h4>
                            <h5>Pelnas: {scenario.profit} €</h5>
                            <small className="text-muted">Confidence: {scenario.confidence} %</small>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}