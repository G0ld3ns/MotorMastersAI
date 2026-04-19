import React from 'react';
import DefectImpactList from '../components/DefectImpactList';

export default function DefectImpactPage() {
    return (
        <div>
            <div className="bg-dark text-white py-3 px-4 mb-4">
                <h5 className="mb-0">Defektų poveikio kainai rodymas</h5>
            </div>
            <DefectImpactList />
        </div>
    );
}