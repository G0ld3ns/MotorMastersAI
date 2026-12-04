import axios from 'axios';

const API = axios.create({
    baseURL: 'http://localhost:8080/api'
});

export const calculateScenario = (data) => API.post('/scenarios/calculate', data);
export const getScenarios = (requestId) => API.get(`/scenarios?request_id=${requestId}`);
// PRIDĖK ŠITĄ:
export const deleteScenario = (id) => API.delete(`/scenarios/${id}`);
// scenarioApi.js
export const getAiRecommendation = (requestId) => API.get(`/scenarios/${requestId}/recommendation`);