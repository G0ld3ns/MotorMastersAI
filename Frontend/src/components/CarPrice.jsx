import { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import "../App.css";

export default function CarPrice() {
    const { requestId } = useParams();
    const [form, setForm] = useState({
        make: "",
        model: "",
        year: "",
        mileage: "",
        fuelType: "",
    });

    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchResults = async () => {
            try {
                const response = await fetch(`http://localhost:8080/api/results/${requestId}`);
                if (!response.ok) {
                    throw new Error(`Request failed: ${response.status}`);
                }
                const data = await response.json();
                setForm({
                    make: data.make || "",
                    model: data.model || "",
                    year: data.year || "",
                    mileage: data.mileage || "",
                    fuelType: data.fuelType || "",
                });
                setResult(data.priceData);
            } catch (err) {
                setError("Nepavyko gauti rezultatų.");
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        if (requestId) {
            fetchResults();
        }
    }, [requestId]);

    const formatPrice = (value, currency = "EUR") => {
        return new Intl.NumberFormat("lt-LT", {
            style: "currency",
            currency,
            maximumFractionDigits: 0,
        }).format(value);
    };

    if (loading) {
        return (
            <div className="app-wrapper">
                <main className="main-content">
                    <section className="hero-text">
                        <h1>Loading...</h1>
                    </section>
                </main>
            </div>
        );
    }


    if (error) {
        return (
            <div className="app-wrapper">
                <main className="main-content">
                    <section className="card error-card">
                        {error}
                    </section>
                </main>
            </div>
        );
    }

    return (
        <div className="app-wrapper">
            <main className="main-content">
                <section className="hero-text">
                    <h1>
                        Kainos <span className="accent">Rezultatai</span>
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
                    </div>
                </section>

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