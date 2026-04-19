import axios from 'axios';

const API = axios.create({
    baseURL: 'http://localhost:8080/api',
    auth: {
        username: 'user',
        password: 'password'
    }
});

export const addDefect = (defect) => API.post('/defects', defect);
export const getDefectImpact = (requestId) =>
    API.get(`/defects/impact?requestId=${requestId}`);