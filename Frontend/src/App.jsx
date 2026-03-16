import { useState } from "react";
import "./App.css";

export default function App() {
    const [form, setForm] = useState({
        make: "",
        model: "",
        year: "",
        mileage: "",
        fuelType: "Diesel",
    });

    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (key, value) => {
        setForm((prev) => ({ ...prev, [key]: value }));
    };

    const handleSearch = async () => {
        setLoading(true);
        setError("");
        setResult(null);

        try {
            const requestBody = {
                make: form.make || null,
                model: form.model || null,
                year: form.year ? Number(form.year) : null,
                mileage: form.mileage ? Number(form.mileage) : null,
                fuelType: form.fuelType || null,
            };

            const response = await fetch("http://localhost:8080/api/price-estimation", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(requestBody),
            });

            if (!response.ok) {
                throw new Error(`Request failed: ${response.status}`);
            }

            const data = await response.json();
            setResult(data);
        } catch (err) {
            console.error(err);
            setError("Nepavyko gauti skelbimų.");
        } finally {
            setLoading(false);
        }
    };

    const formatPrice = (value, currency = "EUR") => {
        if (value == null) return "Nenurodyta";

        return new Intl.NumberFormat("lt-LT", {
            style: "currency",
            currency,
            maximumFractionDigits: 0,
        }).format(value);
    };

    return (
        <div className="app-wrapper">
            <main className="main-content">
                <section className="hero-text">
                    <h1>
                        Panašių <span className="accent">automobilių paieška</span>
                    </h1>
                    <p className="subtitle">
                        Įveskite automobilio kriterijus ir peržiūrėkite rastus panašius skelbimus.
                    </p>
                </section>

                <section className="card">
                    <div className="form-grid">
                        <div className="field">
                            <label>Markė</label>
                            <input
                                value={form.make}
                                onChange={(e) => handleChange("make", e.target.value)}
                                placeholder="Pvz. BMW"
                            />
                        </div>

                        <div className="field">
                            <label>Modelis</label>
                            <input
                                value={form.model}
                                onChange={(e) => handleChange("model", e.target.value)}
                                placeholder="Pvz. 320d"
                            />
                        </div>

                        <div className="field">
                            <label>Metai</label>
                            <input
                                value={form.year}
                                onChange={(e) => handleChange("year", e.target.value)}
                                placeholder="Pvz. 2018"
                            />
                        </div>

                        <div className="field">
                            <label>Rida (km)</label>
                            <input
                                value={form.mileage}
                                onChange={(e) => handleChange("mileage", e.target.value)}
                                placeholder="Pvz. 180000"
                            />
                        </div>

                        <div className="field">
                            <label>Kuro tipas</label>
                            <select
                                value={form.fuelType}
                                onChange={(e) => handleChange("fuelType", e.target.value)}
                            >
                                <option value="">Pasirinkti</option>
                                <option value="Petrol">Benzinas</option>
                                <option value="Diesel">Dyzelinas</option>
                                <option value="Hybrid">Hibridas</option>
                                <option value="Electric">Elektra</option>
                            </select>
                        </div>
                    </div>

                    <button type="button" className="submit-btn" onClick={handleSearch} disabled={loading}>
                        {loading ? "Ieškoma..." : "Ieškoti"}
                    </button>
                </section>

                {error && <section className="card error-card">{error}</section>}

                {result?.listings?.length > 0 && (
                    <section className="results-section">
                        <h3 className="listings-title">
                            Rasti skelbimai
                            <span className="listings-count">{result.listings.length}</span>
                        </h3>

                        <div className="listings-grid">
                            {result.listings.map((listing, index) => (
                                <a
                                    key={index}
                                    className="card listing-card"
                                    href={listing.url}
                                    target="_blank"
                                    rel="noreferrer"
                                >
                                    <div className="listing-title">{listing.title || "Be pavadinimo"}</div>

                                    <div className="listing-price">
                                        {formatPrice(listing.price, result.currency || "EUR")}
                                    </div>

                                    <div className="listing-meta">
                                        {listing.year && <span>{listing.year}</span>}
                                        {listing.mileage && <span>{listing.mileage} km</span>}
                                        {listing.fuelType && <span>{listing.fuelType}</span>}
                                    </div>

                                    <div className="listing-source">{listing.source || "Nežinomas šaltinis"}</div>
                                </a>
                            ))}
                        </div>
                    </section>
                )}

                {result && (!result.listings || result.listings.length === 0) && (
                    <section className="card info-card">
                        <p className="info-message">Skelbimų pagal pasirinktus kriterijus nerasta.</p>
                    </section>
                )}
            </main>
        </div>
    );
}