import { BrowserRouter, Routes, Route } from "react-router-dom";
import PhotoUpload from "./components/PhotoUpload";

function App() {

    const mockRequestId = "f7bbb05b-c1eb-4c6b-acf0-5abaf69c3360";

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