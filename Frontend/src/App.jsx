import { BrowserRouter, Routes, Route } from "react-router-dom";
import PhotoUpload from "./components/PhotoUpload";

function App() {

    const mockRequestId = "test-request-123";

    return (

        <BrowserRouter>

            <Routes>

                <Route
                    path="/upload-test"
                    element={<PhotoUpload requestId={mockRequestId} />}
                />

            </Routes>

        </BrowserRouter>

    );
}

export default App;