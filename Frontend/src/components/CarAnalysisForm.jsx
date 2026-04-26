import { useState } from "react";
import { useNavigate } from "react-router-dom";

import {
    Container,
    Card,
    CardContent,
    Typography,
    TextField,
    Button,
    Alert,
    CircularProgress,
    MenuItem,
    Box
} from "@mui/material";

import Grid from "@mui/material/Grid";

export default function CarAnalysisForm() {

    const navigate = useNavigate();

    const [form, setForm] = useState({
        vin: "",
        make: "",
        model: "",
        year: "",
        mileage: "",
        fuelType: "",
        description: ""
    });

    const [errors, setErrors] = useState({});
    const [loading, setLoading] = useState(false);
    const [submitError, setSubmitError] = useState(null);
    const [vinSearchLoading, setVinSearchLoading] = useState(false);
    const [vinSearchMessage, setVinSearchMessage] = useState(null);


    const transliteration = {
        A: 1, B: 2, C: 3, D: 4, E: 5, F: 6, G: 7, H: 8,
        J: 1, K: 2, L: 3, M: 4, N: 5, P: 7, R: 9,
        S: 2, T: 3, U: 4, V: 5, W: 6, X: 7, Y: 8, Z: 9
    };

    const weights = [8, 7, 6, 5, 4, 3, 2, 10, 0, 9, 8, 7, 6, 5, 4, 3, 2];

    function validateVIN(vin) {
        const value = vin.trim().toUpperCase();

        // VIN is optional because user can fill everything manually.
        if (!value) return "";

        if (value.length !== 17) {
            return "VIN turi būti tiksliai 17 simbolių ilgio";
        }

        if (!/^[A-HJ-NPR-Z0-9]{17}$/.test(value)) {
            return "VIN turi netinkamų simbolių. Raidės I, O ir Q neleidžiamos.";
        }

        return "";
    }

    function getVinError(vin) {
        return validateVIN(vin);
    }

    function normalizeManufacturer(manufacturer) {
        if (!manufacturer || manufacturer === "Unknown") return "";
        return manufacturer.replace(/\s*\([^)]*\)\s*/g, "").trim();
    }

    const validate = () => {
        const newErrors = {};
        const vinError = getVinError(form.vin);

        if (vinError) {
            newErrors.vin = vinError;
        }

        if (!form.year) newErrors.year = "Reikalingi metai";
        if (!form.mileage) newErrors.mileage = "Reikalinga rida";

        return newErrors;
    };

    const handleChange = (e) => {
        const { name, value } = e.target;

        const nextForm = {
            ...form,
            [name]: name === "vin" ? value.toUpperCase() : value
        };

        setForm(nextForm);

        if (name === "vin") {
            setVinSearchMessage(null);

            const vinError = getVinError(value);

            setErrors((currentErrors) => ({
                ...currentErrors,
                vin: vinError || undefined
            }));
        }
    };

    const handleVinSearch = async () => {
        const vin = form.vin.trim().toUpperCase();
        const vinError = getVinError(vin);

        setVinSearchMessage(null);

        if (vinError) {
            setErrors((currentErrors) => ({
                ...currentErrors,
                vin: vinError
            }));
            return;
        }

        if (!vin) {
            setErrors((currentErrors) => ({
                ...currentErrors,
                vin: "Enter a VIN before searching"
            }));
            return;
        }

        setVinSearchLoading(true);

        try {
            const response = await fetch("http://localhost:8080/api/vin/decode", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ vin })
            });

            const decoded = await response.json();

            if (!response.ok || decoded.valid === false) {
                setErrors((currentErrors) => ({
                    ...currentErrors,
                    vin: "Invalid VIN code"
                }));
                setVinSearchMessage(null);
                return;
            }

            const decodedMake = normalizeManufacturer(decoded.manufacturer);
            const decodedYear =
                decoded.year && decoded.year > 0 ? decoded.year.toString() : "";

            setForm((currentForm) => ({
                ...currentForm,
                vin: decoded.vin || vin,
                make: decodedMake || currentForm.make,
                year: decodedYear || currentForm.year
            }));

            setErrors((currentErrors) => ({
                ...currentErrors,
                vin: undefined,
                year: decodedYear ? undefined : currentErrors.year
            }));

            if (decodedMake || decodedYear) {
                setVinSearchMessage("VIN duomenys rasti. Laukai buvo užpildyti, kur įmanoma.");
            } else {
                setVinSearchMessage(
                    "VIN yra tinkamas, tačiau transporto priemonės duomenų rasti nepavyko. Laukus galite užpildyti rankiniu būdu."
                );
            }
        } catch (err) {
            console.error(err);

            setVinSearchMessage(null);

            setErrors((currentErrors) => ({
                ...currentErrors,
                vin: "Nepavyko atlikti VIN paieškos. Galite tęsti rankiniu būdu."
            }));
        } finally {
            setVinSearchLoading(false);
        }
    };

    const handleSubmit = async (e) => {

        e.preventDefault();

        setSubmitError(null);

        const validationErrors = validate();

        if (Object.keys(validationErrors).length > 0) {
            setErrors(validationErrors);
            return;
        }

        setLoading(true);

        const data = {
            vin: form.vin.trim() ? form.vin.trim().toUpperCase() : null,
            make: form.make,
            model: form.model,
            year: parseInt(form.year),
            mileage: parseInt(form.mileage),
            fuelType: form.fuelType,
            description: form.description
        };

        try {

            const response = await fetch("http://localhost:8080/analysis", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(data)
            });

            if (!response.ok) {

                let errorData = null;

                try {
                    errorData = await response.json();
                } catch {
                    // ignore JSON parse errors
                }

                if (errorData && errorData.errors) {

                    const backendErrors = {};

                    errorData.errors.forEach((msg) => {

                        if (msg.includes("Year")) backendErrors.year = msg;
                        if (msg.includes("Mileage")) backendErrors.mileage = msg;

                    });

                    setErrors(backendErrors);

                } else {
                    setSubmitError("Server error occurred. Please try again.");
                }

                setLoading(false);
                return;

            }

            const result = await response.json();

            const requestId = result.request_id || result.requestId || result.id;

            if (!requestId) {
                setSubmitError("No request id returned by server");
                setLoading(false);
                return;
            }

            // Saugau request ID localStorage
            localStorage.setItem('lastRequestId', requestId);

            navigate(`/upload/${requestId}`);

        } catch (err) {

            console.error(err);
            setSubmitError("Network error, please try again");

        } finally {

            setLoading(false);

        }

    };

    return (

        <Container maxWidth="md" sx={{ mt: 6 }}>

            <Card elevation={4}>
                <CardContent>

                    <Typography variant="h4" gutterBottom>
                        Automobiliu rinkos kainos analizė
                    </Typography>

                    <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                        Įveskite transporto priemonės duomenis, kad sugeneruotumėte preliminarią rinkos analizę.
                    </Typography>

                    {submitError && (
                        <Alert severity="error" sx={{ mb: 2 }}>{submitError}</Alert>
                    )}

                    {vinSearchMessage && (
                        <Alert severity="success" sx={{ mb: 2 }}>
                            {vinSearchMessage}
                        </Alert>
                    )}

                    <form onSubmit={handleSubmit}>

                        <Grid container spacing={2}>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <Box sx={{ display: "flex", gap: 1, alignItems: "flex-start" }}>
                                    <TextField
                                        label="VIN"
                                        name="vin"
                                        value={form.vin}
                                        onChange={handleChange}
                                        error={!!errors.vin}
                                        helperText={errors.vin || "Įveskite informacija rankiniu būdu arba spauskite „Search“, kad užpildytumėte automatiškai."}
                                        fullWidth
                                    />

                                    <Button
                                        type="button"
                                        variant="outlined"
                                        onClick={handleVinSearch}
                                        disabled={vinSearchLoading || !!getVinError(form.vin) || !form.vin.trim()}
                                        sx={{ minWidth: 105, height: 56 }}
                                    >
                                        {vinSearchLoading ? <CircularProgress size={22} /> : "Search"}
                                    </Button>
                                </Box>
                            </Grid>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <TextField
                                    label="Markė"
                                    name="make"
                                    value={form.make}
                                    onChange={handleChange}
                                    fullWidth
                                />
                            </Grid>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <TextField
                                    label="Modelis"
                                    name="model"
                                    value={form.model}
                                    onChange={handleChange}
                                    fullWidth
                                />
                            </Grid>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <TextField
                                    label="Metai"
                                    name="year"
                                    type="number"
                                    value={form.year}
                                    onChange={handleChange}
                                    error={!!errors.year}
                                    helperText={errors.year}
                                    fullWidth
                                />
                            </Grid>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <TextField
                                    label="Rida (km)"
                                    name="mileage"
                                    type="number"
                                    value={form.mileage}
                                    onChange={handleChange}
                                    error={!!errors.mileage}
                                    helperText={errors.mileage}
                                    fullWidth
                                />
                            </Grid>

                            <Grid size={{ xs: 12, md: 6 }}>
                                <TextField
                                    select
                                    label="Kuro tipas"
                                    name="fuelType"
                                    value={form.fuelType}
                                    onChange={handleChange}
                                    fullWidth
                                >
                                    <MenuItem value="">Pasirinkite kuro tipą</MenuItem>
                                    <MenuItem value="Benzinas">Benzinas</MenuItem>
                                    <MenuItem value="Diesel">Dyzelinas</MenuItem>
                                    <MenuItem value="Hybrid">Hybridas (Kuras/elektra)</MenuItem>
                                    <MenuItem value="Electric">Elektra</MenuItem>
                                </TextField>
                            </Grid>

                            <Grid size={{ xs: 12 }}>
                                <TextField
                                    label="Aprašymas (Description)"
                                    name="description"
                                    value={form.description}
                                    onChange={handleChange}
                                    multiline
                                    rows={5}
                                    fullWidth
                                    placeholder="Įveskite skelbimo tekstą arba aprašymą... pvz.: Automobilis su rūdimis, yra įbrėžimų, variklis bilda."
                                    helperText="Gemini automatiškai aptiks defektus iš teksto"
                                />
                            </Grid>

                            <Grid size={{ xs: 12 }}>

                                <Button
                                    type="submit"
                                    variant="contained"
                                    size="large"
                                    disabled={loading}
                                >
                                    {loading ? <CircularProgress size={24}/> : "Skaičiuoti"}
                                </Button>

                            </Grid>

                        </Grid>

                    </form>

                </CardContent>
            </Card>

        </Container>

    );

}