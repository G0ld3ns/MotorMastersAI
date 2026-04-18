import { BrowserRouter, Routes, Route } from "react-router-dom";
import CarAnalysisForm from "./components/CarAnalysisForm";

function App() {
    return (
        <BrowserRouter>
            <Routes>

                <Route path="/analysis" element={<CarAnalysisForm />} />

            </Routes>
        </BrowserRouter>
    );
}