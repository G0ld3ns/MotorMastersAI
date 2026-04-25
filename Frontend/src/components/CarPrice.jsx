import { useEffect, useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import "../App.css";

export default function CarPrice() {
    const { requestId } = useParams();
    const navigate = useNavigate();

    const [requestData, setRequestData] = useState({
        make: "",
        model: "",
        year: "",
        mileage: "",
        fuelType: "",
    });

    const [priceData, setPriceData] = useState(null);
    const [listings, setListings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [maxAgeDays, setMaxAgeDays] = useState(14);
    const [minPrice, setMinPrice] = useState("");
    const [maxPrice, setMaxPrice] = useState("");

    useEffect(() => {
        const fetchResults = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await fetch(`http://localhost:8080/api/results/${requestId}`);

                if (!response.ok) {
                    throw new Error(`Request failed: ${response.status}`);
                }

                const data = await response.json();

                setRequestData({
                    make: data.make || "",
                    model: data.model || "",
                    year: data.year || "",
                    mileage: data.mileage || "",
                    fuelType: data.fuelType || "",
                });

                setPriceData(data.priceData || null);
                setListings(data.priceData?.listings || []);
            } catch (err) {
                console.error(err);
                setError("Nepavyko gauti rezultatų.");
            } finally {
                setLoading(false);
            }
        };

        if (requestId) {
            fetchResults();
        }
    }, [requestId]);

    const formatPrice = (value, currency = "EUR") => {
        if (value == null) return "Nenurodyta";

        return new Intl.NumberFormat("lt-LT", {
            style: "currency",
            currency,
            maximumFractionDigits: 0,
        }).format(value);
    };

    const formatDate = (value) => {
        if (!value) return "Data nerasta";

        const date = new Date(value);

        if (Number.isNaN(date.getTime())) {
            return "Data nerasta";
        }

        return new Intl.DateTimeFormat("lt-LT", {
            dateStyle: "short",
            timeStyle: "short",
        }).format(date);
    };

    const isListingFresh = (listing) => {
        if (!listing.createdAt) return false;

        const createdAt = new Date(listing.createdAt);

        if (Number.isNaN(createdAt.getTime())) {
            return false;
        }

        const minDate = new Date();
        minDate.setDate(minDate.getDate() - Number(maxAgeDays || 14));

        return createdAt >= minDate;
    };

    const filteredListings = listings.filter((listing) => {
        const price = Number(listing.price || 0);

        if (!isListingFresh(listing)) return false;
        if (minPrice !== "" && price < Number(minPrice)) return false;
        if (maxPrice !== "" && price > Number(maxPrice)) return false;

        return true;
    });

    if (loading) {
        return (
            <div className="app-wrapper">
                <main className="main-content">
                    <section className="hero-text">
                        <h1>Kraunami <span className="accent">rezultatai</span>...</h1>
                        <p className="subtitle">Analizuojame kainą ir panašius skelbimus.</p>
                    </section>
                </main>
            </div>
        );
    }

    if (error) {
        return (
            <div className="app-wrapper">
                <main className="main-content">
                    <section className="card error-card">{error}</section>
                    <section>
                        <Link to="/analysis" className="submit-btn" style={{ textDecoration: "none" }}>
                            Grįžti atgal
                        </Link>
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
                        Kainos <span className="accent">įvertinimas</span>
                    </h1>
                    <p className="subtitle">
                        Čia matote preliminarią automobilio rinkos kainą ir panašius rastus skelbimus.
                    </p>
                </section>

                <section className="card">
                    <div className="form-grid">
                        <div className="field">
                            <label>Markė</label>
                            <input value={requestData.make} readOnly />
                        </div>

                        <div className="field">
                            <label>Modelis</label>
                            <input value={requestData.model} readOnly />
                        </div>

                        <div className="field">
                            <label>Metai</label>
                            <input value={requestData.year} readOnly />
                        </div>

                        <div className="field">
                            <label>Rida (km)</label>
                            <input value={requestData.mileage} readOnly />
                        </div>

                        <div className="field">
                            <label>Kuro tipas</label>
                            <input value={requestData.fuelType} readOnly />
                        </div>
                    </div>
                </section>

                {priceData && (
                    <section className="results-section">
                        <div className="price-cards">
                            <div className="card price-card">
                                <div className="price-label">Vidutinė kaina</div>
                                <div className="main-price">
                                    <div className="price-value">
                                        {formatPrice(priceData.estimatedPrice, priceData.currency || "EUR")}
                                    </div>
                                </div>
                            </div>

                            <div className="card price-card">
                                <div className="price-label">Kainų intervalas</div>
                                <div className="price-range">
                                    <span className="range-min">
                                        {formatPrice(priceData.priceRangeMin, priceData.currency || "EUR")}
                                    </span>
                                    <span className="range-sep"> – </span>
                                    <span className="range-max">
                                        {formatPrice(priceData.priceRangeMax, priceData.currency || "EUR")}
                                    </span>
                                </div>
                            </div>
                        </div>

                        {priceData.isPreliminary && (
                            <section className="card info-card">
                                <p className="info-message">
                                    Tai preliminarus įvertinimas, nes trūksta dalies duomenų.
                                </p>

                                {priceData.missingFields?.length > 0 && (
                                    <p className="missing-fields">
                                        Trūkstami laukai:{" "}
                                        <span>{priceData.missingFields.join(", ")}</span>
                                    </p>
                                )}
                            </section>
                        )}

                        <div>
                            <h3 className="listings-title">
                                Panašūs skelbimai
                                <span className="listings-count">{filteredListings.length}</span>
                            </h3>

                            <section className="card filters-card">
                                <div className="form-grid">
                                    <div className="field">
                                        <label>Skelbimo amžius dienomis</label>
                                        <input
                                            type="number"
                                            min="1"
                                            value={maxAgeDays}
                                            onChange={(e) => setMaxAgeDays(e.target.value)}
                                        />
                                    </div>

                                    <div className="field">
                                        <label>Min. kaina</label>
                                        <input
                                            type="number"
                                            min="0"
                                            value={minPrice}
                                            onChange={(e) => setMinPrice(e.target.value)}
                                            placeholder="Pvz. 5000"
                                        />
                                    </div>

                                    <div className="field">
                                        <label>Max. kaina</label>
                                        <input
                                            type="number"
                                            min="0"
                                            value={maxPrice}
                                            onChange={(e) => setMaxPrice(e.target.value)}
                                            placeholder="Pvz. 20000"
                                        />
                                    </div>
                                </div>
                            </section>

                            {filteredListings.length > 0 ? (
                                <div className="listings-grid">
                                    {filteredListings.map((listing, index) => (
                                        <a
                                            key={index}
                                            className="card listing-card"
                                            href={listing.url || "#"}
                                            target="_blank"
                                            rel="noreferrer"
                                        >
                                            <div className="listing-title">
                                                {listing.title || "Be pavadinimo"}
                                            </div>

                                            <div className="listing-price">
                                                {formatPrice(listing.price, priceData.currency || "EUR")}
                                            </div>

                                            <div className="listing-meta">
                                                {listing.year && <span>{listing.year}</span>}
                                                {listing.mileage && <span>{listing.mileage} km</span>}
                                                {listing.fuelType && <span>{listing.fuelType}</span>}
                                            </div>

                                            <div className="listing-source">
                                                {listing.source || "Nežinomas šaltinis"}
                                            </div>

                                            <div className="listing-date">
                                                Last updated: {formatDate(listing.createdAt)}
                                            </div>
                                        </a>
                                    ))}
                                </div>
                            ) : (
                                <section className="card info-card">
                                    <p className="info-message">
                                        Tinkamų panašių skelbimų pagal pasirinktus filtrus nerasta.
                                    </p>
                                </section>
                            )}
                        </div>
                    </section>
                )}

                <div style={{ marginBottom: "16px" }}>
                    <button
                        type="button"
                        onClick={() => navigate("/")}
                        style={{
                            padding: "10px 16px",
                            borderRadius: "10px",
                            border: "none",
                            background: "#2563eb",
                            color: "white",
                            cursor: "pointer",
                            fontWeight: "600"
                        }}
                    >
                        ← Back
                    </button>
                </div>
            </main>
        </div>
    );
}