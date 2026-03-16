import React, { useState } from 'react';
import { calculateScenario } from '../../services/scenarioApi';

export default function ScenarioForm({ onResult }) {
    const [form, setForm] = useState({
        requestId: '',
        scenarioType: 'SELL_AS_IS',
        revenue: '',
        purchasePrice: '',
        repairCost: '',
        logisticsCost: '',
        confidence: ''
    });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const handleSubmit = async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await calculateScenario({
                ...form,
                revenue: parseFloat(form.revenue),
                purchasePrice: parseFloat(form.purchasePrice),
                repairCost: parseFloat(form.repairCost) || 0,
                logisticsCost: parseFloat(form.logisticsCost) || 0,
                confidence: parseFloat(form.confidence)
            });
            onResult(res.data);
        } catch (err) {
            setError('Klaida skaičiuojant scenarijų');
        }
        setLoading(false);
    };

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h5 className="card-title mb-3">Naujas scenarijus</h5>

                <div className="row">
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Užklausos ID"
                               value={form.requestId}
                               onChange={e => setForm({...form, requestId: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-2">
                        <select className="form-select"
                                value={form.scenarioType}
                                onChange={e => setForm({...form, scenarioType: e.target.value})}>
                            <option value="SELL_AS_IS">Parduoti dabar</option>
                            <option value="REPAIR_THEN_SELL">Remontuoti ir parduoti</option>
                            <option value="EXPORT">Eksportuoti</option>
                        </select>
                    </div>
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Pajamos (€)"
                               type="number" value={form.revenue}
                               onChange={e => setForm({...form, revenue: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Pirkimo kaina (€)"
                               type="number" value={form.purchasePrice}
                               onChange={e => setForm({...form, purchasePrice: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Remonto sąnaudos (€)"
                               type="number" value={form.repairCost}
                               onChange={e => setForm({...form, repairCost: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Logistika (€) – tik eksportui"
                               type="number" value={form.logisticsCost}
                               onChange={e => setForm({...form, logisticsCost: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-2">
                        <input className="form-control" placeholder="Confidence (%)"
                               type="number" value={form.confidence}
                               onChange={e => setForm({...form, confidence: e.target.value})}/>
                    </div>
                </div>

                {error && <div className="alert alert-danger mt-2">{error}</div>}

                <button className="btn btn-primary mt-2"
                        onClick={handleSubmit} disabled={loading}>
                    {loading ? 'Skaičiuojama...' : 'Skaičiuoti'}
                </button>
            </div>
        </div>
    );
}