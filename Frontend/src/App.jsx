import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import PhotoUpload from "./components/PhotoUpload";
import CarAnalysisForm from "./components/CarAnalysisForm";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/analysis" element={<CarAnalysisForm />} />
        <Route path="/upload/:requestId" element={<PhotoUpload />} />
        <Route path="*" element={<Navigate to="/analysis" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;