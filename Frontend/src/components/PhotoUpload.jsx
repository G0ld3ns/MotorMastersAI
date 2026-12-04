import { useState } from "react";
import { useParams, useNavigate } from "react-router-dom";

import {
    Container,
    Card,
    CardContent,
    Typography,
    Grid,
    Button,
    Alert,
    CircularProgress
} from "@mui/material";

export default function PhotoUpload() {

    const { requestId } = useParams();
    const navigate = useNavigate();

    const [files, setFiles] = useState([]);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(false);

    const allowedTypes = ["image/jpeg", "image/png", "image/webp"];

    const handleChange = (event) => {

        const selectedFiles = Array.from(event.target.files);

        if (selectedFiles.length > 5) {
            setError("Maximum 5 images allowed");
            return;
        }

        for (let file of selectedFiles) {
            if (!allowedTypes.includes(file.type)) {
                setError("Allowed formats: jpg, png, webp");
                return;
            }
        }

        setError(null);

        const previewFiles = selectedFiles.map(file => ({
            file,
            preview: URL.createObjectURL(file)
        }));

        setFiles(previewFiles);
    };

    const handleUpload = async () => {

        if (!requestId) {
            setError("Missing request ID");
            return;
        }

        const formData = new FormData();

        files.forEach(f => {
            formData.append("files", f.file);
        });

        setLoading(true);

        try {

            const resp = await fetch(`http://localhost:8080/upload-photos/${requestId}`, {
                method: "POST",
                body: formData
            });

            if (!resp.ok) {
                setError("Upload failed");
            } else {
                // Navigate to the price page on successful upload
                navigate(`/price/${requestId}`);
            }

            // eslint-disable-next-line no-unused-vars
        } catch (e) {
            setError("Upload failed");
        }

        setLoading(false);
    };

    if (loading) {
        return (
            <Container maxWidth="sm" sx={{ mt: 10, textAlign: "center" }}>
                <CircularProgress size={70} />
                <Typography variant="h5" sx={{ mt: 3 }}>
                    AI is analyzing the car photos...
                </Typography>
            </Container>
        );
    }

    if (!requestId) {
        return (
            <Container maxWidth="sm" sx={{ mt: 10 }}>
                <Alert severity="error">Missing request ID in URL</Alert>
            </Container>
        );
    }

    return (

        <Container maxWidth="md" sx={{ mt: 5 }}>

            <Card>
                <CardContent>

                    <Typography variant="h5" gutterBottom>
                        Įkelkite automobilio nuotraukas
                    </Typography>

                    <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                        Request ID: {requestId}
                    </Typography>

                    <input
                        type="file"
                        multiple
                        accept="image/png, image/jpeg, image/webp"
                        onChange={handleChange}
                    />

                    {error && (
                        <Alert severity="error" sx={{ mt: 2 }}>
                            {error}
                        </Alert>
                    )}

                    <Grid container spacing={2} sx={{ mt: 2 }}>
                        {files.map((f, index) => (
                            <Grid item key={index}>
                                <img
                                    src={f.preview}
                                    alt="preview"
                                    width="140"
                                    style={{ borderRadius: 8 }}
                                />
                            </Grid>
                        ))}
                    </Grid>

                    <Button
                        variant="contained"
                        sx={{ mt: 3 }}
                        disabled={files.length === 0}
                        onClick={handleUpload}
                    >
                        Pradėti kainos analize
                    </Button>

                </CardContent>
            </Card>

        </Container>

    );
}