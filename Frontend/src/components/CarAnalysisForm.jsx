import { useState } from "react";
import { useNavigate } from "react-router-dom";

import {
  Container,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Grid,
  Alert,
  CircularProgress
} from "@mui/material";

export default function CarAnalysisForm() {

  const navigate = useNavigate();

  const [form, setForm] = useState({
    vin: "",
    make: "",
    model: "",
    year: "",
    mileage: "",
    defects: ""
  });

  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);

  const validate = () => {

    const newErrors = {};

    if (!form.vin) {
      newErrors.vin = "VIN code is required";
    } else if (form.vin.length !== 17) {
      newErrors.vin = "VIN must be exactly 17 characters";
    }

    if (!form.year) newErrors.year = "Year is required";
    if (!form.mileage) newErrors.mileage = "Mileage is required";

    return newErrors;
  };

  const handleChange = (e) => {

    setForm({
      ...form,
      [e.target.name]: e.target.value
    });

  };

  const handleSubmit = async (e) => {

    e.preventDefault();

    const validationErrors = validate();

    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setLoading(true);

    const data = {
      vin: form.vin,
      make: form.make,
      model: form.model,
      year: parseInt(form.year),
      mileage: parseInt(form.mileage),
      defects: form.defects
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

        const errorData = await response.json();

        if (errorData.errors) {

          const backendErrors = {};

          errorData.errors.forEach((msg) => {

            if (msg.includes("Year")) backendErrors.year = msg;
            if (msg.includes("Mileage")) backendErrors.mileage = msg;

          });

          setErrors(backendErrors);

        }

        setLoading(false);
        return;

      }

      const result = await response.json();

      navigate(`/analysis/${result.request_id}`);

    } catch (err) {

      console.error(err);

    } finally {

      setLoading(false);

    }

  };

  return (

      <Container maxWidth="md" sx={{ mt: 6 }}>

        <Card elevation={4}>
          <CardContent>

            <Typography variant="h4" gutterBottom>
              Car Market Analysis
            </Typography>

            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              Enter vehicle details to generate a preliminary market analysis.
            </Typography>

            <form onSubmit={handleSubmit}>

              <Grid container spacing={2}>

                <Grid item xs={12}>
                  <TextField
                      label="VIN"
                      name="vin"
                      value={form.vin}
                      onChange={handleChange}
                      error={!!errors.vin}
                      helperText={errors.vin}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12} md={6}>
                  <TextField
                      label="Make"
                      name="make"
                      value={form.make}
                      onChange={handleChange}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12} md={6}>
                  <TextField
                      label="Model"
                      name="model"
                      value={form.model}
                      onChange={handleChange}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12} md={6}>
                  <TextField
                      label="Year"
                      name="year"
                      type="number"
                      value={form.year}
                      onChange={handleChange}
                      error={!!errors.year}
                      helperText={errors.year}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12} md={6}>
                  <TextField
                      label="Mileage (km)"
                      name="mileage"
                      type="number"
                      value={form.mileage}
                      onChange={handleChange}
                      error={!!errors.mileage}
                      helperText={errors.mileage}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12}>
                  <TextField
                      label="Known Defects"
                      name="defects"
                      value={form.defects}
                      onChange={handleChange}
                      multiline
                      rows={3}
                      fullWidth
                  />
                </Grid>

                <Grid item xs={12}>

                  <Button
                      type="submit"
                      variant="contained"
                      size="large"
                      disabled={loading}
                  >
                    {loading ? <CircularProgress size={24}/> : "Analyze Vehicle"}
                  </Button>

                </Grid>

              </Grid>

            </form>

          </CardContent>
        </Card>

      </Container>

  );

}