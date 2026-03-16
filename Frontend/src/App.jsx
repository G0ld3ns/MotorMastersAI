import { useState } from "react";
import "./App.css";

export default function App() {
    const [form, setForm] = useState({
        make: "BMW",
        model: "320d",
        year: "2018",
        mileage: "180000",
        fuelType: "Diesel",
        transmission: "Automatic",
    });

    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (key, value) => {
        setForm((prev) => ({ ...prev, [key]: value }));
    };

    const handleEstimate = async () => {
        setLoading(true);
        setError("");
        setResult(null);

        try {
            const requestBody = {
                make: form.make,
                model: form.model,
                year: Number(form.year),
                mileage: Number(form.mileage),
                fuelType: form.fuelType,
                transmission: form.transmission,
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
            setError("Nepavyko gauti kainos įvertinimo.");
            console.error(err);
        } finally {
            setLoading(false);
        }
    };

    const formatPrice = (value, currency = "EUR") => {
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
                        Kainos <span className="accent">Skaičiuoklė</span>
                    </h1>
                </section>

                <section className="card">
                    <div className="form-grid">
                        <div className="field">
                            <label>Make</label>
                            <input
                                value={form.make}
                                readOnly
                                placeholder="e.g. BMW"
                            />
                        </div>

                        <div className="field">
                            <label>Model</label>
                            <input
                                value={form.model}
                                readOnly
                                placeholder="e.g. 320d"
                            />
                        </div>

                        <div className="field">
                            <label>Year</label>
                            <input
                                value={form.year}
                                readOnly
                                placeholder="e.g. 2018"
                            />
                        </div>

                        <div className="field">
                            <label>Mileage (km)</label>
                            <input
                                value={form.mileage}
                                readOnly
                                placeholder="e.g. 180000"
                            />
                        </div>

                        <div className="field">
                            <label>Fuel Type</label>
                            <select value={form.fuelType} disabled>
                                <option value="Any">Any</option>
                                <option value="Petrol">Petrol</option>
                                <option value="Diesel">Diesel</option>
                                <option value="Hybrid">Hybrid</option>
                                <option value="Electric">Electric</option>
                            </select>
                        </div>

                        <div className="field">
                            <label>Transmission</label>
                            <select value={form.transmission} disabled>
                                <option value="Any">Any</option>
                                <option value="Manual">Manual</option>
                                <option value="Automatic">Automatic</option>
                            </select>
                        </div>
                    </div>

                    <button className="submit-btn" onClick={handleEstimate} disabled={loading}>
                        {loading ? "Skaičiuojama..." : "Skaičiuoti"}
                    </button>
                </section>

                {error && (
                    <section className="card error-card">
                        {error}
                    </section>
                )}

                {result && (
                    <section className="results-section">
                        <div className="price-cards">
                            <div className="card price-card">
                                <div className="price-label">Vidutinė kaina</div>
                                <div className="main-price">
                                    <div className="price-value">
                                        {formatPrice(result.estimatedPrice, result.currency)}
                                    </div>
                                </div>
                            </div>

                            <div className="card price-card">
                                <div className="price-label">Kainų intervalas</div>
                                <div className="price-range">
                  <span className="range-min">
                    {formatPrice(result.priceRangeMin, result.currency)}
                  </span>
                                    <span className="range-sep"> – </span>
                                    <span className="range-max">
                    {formatPrice(result.priceRangeMax, result.currency)}
                  </span>
                                </div>
                            </div>
                        </div>

                        {result.listings?.length > 0 && (
                            <div>
                                <h3 className="listings-title">
                                    Panašūs skelbimai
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
                                            <div className="listing-title">{listing.title}</div>
                                            <div className="listing-price">
                                                {formatPrice(listing.price, result.currency)}
                                            </div>
                                            <div className="listing-meta">
                                                <span>{listing.year}</span>
                                                <span>{listing.mileage} km</span>
                                                <span>{listing.fuelType}</span>
                                            </div>
                                            <div className="listing-source">{listing.source}</div>
                                        </a>
                                    ))}
                                </div>
                            </div>
                        )}
                    </section>
                )}
            </main>
        </div>
    );
}