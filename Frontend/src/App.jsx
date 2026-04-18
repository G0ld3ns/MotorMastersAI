import { BrowserRouter, Routes, Route } from "react-router-dom";
import CarAnalysisForm from "./components/CarPrice.jsx";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/analysis" element={<CarAnalysisForm />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;