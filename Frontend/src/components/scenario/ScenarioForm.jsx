import React, { useState } from 'react';
import { calculateScenario } from '../../services/scenarioApi';

export default function ScenarioForm({ onResult, initialRevenue = '', initialRepairCost = '', requestId }) {
    const [form, setForm] = useState({
        scenarioType: 'SELL_AS_IS',
        revenue: initialRevenue,
        purchasePrice: '',
        repairCost: initialRepairCost,
        logisticsCost: ''
    });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const handleSubmit = async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await calculateScenario({
                ...form,
                requestId: requestId, // DABAR ŠIS KINTAMASIS BUS MATOMAS
                revenue: parseFloat(form.revenue) || 0,
                purchasePrice: parseFloat(form.purchasePrice) || 0,
                repairCost: parseFloat(form.repairCost) || 0,
                logisticsCost: parseFloat(form.logisticsCost) || 0
            });
            onResult(res.data);
        } catch (err) {
            console.error("Siuntimo klaida:", err);
            setError('Klaida skaičiuojant scenarijų');
        }
        setLoading(false);
    };

    return (
        <div className="card mb-4">
            <div className="card-body">
                <h5 className="card-title mb-3">Naujas scenarijus</h5>

                <div className="row">
                    <div className="col-md-6 mb-3">
                        <label className="form-label" style={{fontSize: '0.85rem', marginBottom: '0.3rem', display: 'block', textAlign: 'left'}}>Scenarijaus tipas</label>
                        <select className="form-select"
                                value={form.scenarioType}
                                onChange={e => setForm({...form, scenarioType: e.target.value})}>
                            <option value="SELL_AS_IS">Parduoti dabar</option>
                            <option value="REPAIR_THEN_SELL">Remontuoti ir parduoti</option>
                            <option value="EXPORT">Eksportuoti</option>
                        </select>
                    </div>
                    <div className="col-md-6 mb-3">
                        <label className="form-label" style={{fontSize: '0.85rem', marginBottom: '0.3rem', display: 'block', textAlign: 'left'}}>Pajamos (€)</label>
                        <input className="form-control"
                               type="number" value={form.revenue}
                               onChange={e => setForm({...form, revenue: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-3">
                        <label className="form-label" style={{fontSize: '0.85rem', marginBottom: '0.3rem', display: 'block', textAlign: 'left'}}>Pirkimo kaina (€)</label>
                        <input className="form-control"
                               type="number" value={form.purchasePrice}
                               onChange={e => setForm({...form, purchasePrice: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-3">
                        <label className="form-label" style={{fontSize: '0.85rem', marginBottom: '0.3rem', display: 'block', textAlign: 'left'}}>Remonto sąnaudos (€)</label>
                        <input className="form-control"
                               type="number" value={form.repairCost}
                               onChange={e => setForm({...form, repairCost: e.target.value})}/>
                    </div>
                    <div className="col-md-6 mb-3">
                        <label className="form-label" style={{fontSize: '0.85rem', marginBottom: '0.3rem', display: 'block', textAlign: 'left'}}>Logistika (€) – tik eksportui</label>
                        <input className="form-control"
                               type="number" value={form.logisticsCost}
                               onChange={e => setForm({...form, logisticsCost: e.target.value})}/>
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