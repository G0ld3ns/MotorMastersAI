import { useState, useEffect } from "react";

const STATUS_CONFIG = {
    COMPLETED: { label: "Atlikta",   color: "#198754", bg: "#f0fff4" },
    FAILED:    { label: "Nepavyko", color: "#dc3545", bg: "#fff5f5" },
    PENDING:   { label: "Vykdoma",  color: "#fd7e14", bg: "#fff8f0" },
};

const HARDCODED_HISTORY = [
    {
        id: 1,
        userId: "user-001",
        carMake: "Toyota",
        carModel: "Corolla",
        carYear: 2018,
        analysisResult: "Rasta defektų: rūdys, įbrėžimai",
        status: "COMPLETED",
        createdAt: "2026-03-16T10:00:00",
    },
    {
        id: 2,
        userId: "user-001",
        carMake: "BMW",
        carModel: "320d",
        carYear: 2020,
        analysisResult: "Rasta defektų: variklio problema, dažų pažeidimas",
        status: "COMPLETED",
        createdAt: "2026-03-15T14:30:00",
    },
    {
        id: 3,
        userId: "user-001",
        carMake: "Volkswagen",
        carModel: "Golf",
        carYear: 2019,
        analysisResult: "Defektų nerasta",
        status: "COMPLETED",
        createdAt: "2026-03-14T09:15:00",
    },
    {
        id: 4,
        userId: "user-001",
        carMake: "Audi",
        carModel: "A4",
        carYear: 2017,
        analysisResult: null,
        status: "FAILED",
        createdAt: "2026-03-13T16:45:00",
    },
];

export default function AnalysisHistory() {
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selected, setSelected] = useState(null);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchHistory = async () => {
            try {
                const response = await fetch("http://localhost:8080/analysis");
                if (!response.ok) throw new Error(`Serverio klaida: ${response.status}`);
                const data = await response.json();
                const mapped = data.map(item => ({
                    id: item.requestId,
                    userId: "–",
                    carMake: item.make,
                    carModel: item.model,
                    carYear: item.year,
                    analysisResult: item.defects,
                    status: item.status || "COMPLETED",
                    createdAt: item.createdAt,
                }));
                setHistory(mapped);
            } catch (err) {
                setError(`Nepavyko gauti istorijos: ${err.message}`);
            } finally {
                setLoading(false);
            }
        };

        fetchHistory();
    }, []);

    const formatDate = (dateVal) => {
        if (!dateVal) return "–";
        const d = Array.isArray(dateVal)
            ? new Date(dateVal[0], dateVal[1] - 1, dateVal[2], dateVal[3] ?? 0, dateVal[4] ?? 0)
            : new Date(dateVal);
        if (isNaN(d)) return "–";
        return d.toLocaleDateString("lt-LT", {
            year: "numeric",
            month: "2-digit",
            day: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
        });
    };

    if (loading) return <div style={styles.loading}>Kraunama...</div>;
    if (error) return <div style={styles.error}>⚠️ {error}</div>;

    return (
        <div style={styles.container}>
            <h2 style={styles.heading}>📋 Analizių istorija</h2>

            {history.length === 0 ? (
                <p style={styles.empty}>Analizių istorija tuščia.</p>
            ) : (
                <div style={styles.list}>
                    {history.map((item) => {
                        const cfg = STATUS_CONFIG[item.status] || STATUS_CONFIG.PENDING;
                        const isSelected = selected?.id === item.id;

                        return (
                            <div
                                key={item.id}
                                style={{
                                    ...styles.card,
                                    border: isSelected
                                        ? "2px solid #1a1a2e"
                                        : "1px solid #e0e0e0",
                                }}
                                onClick={() => setSelected(isSelected ? null : item)}
                            >
                                {/* ── Card header ── */}
                                <div style={styles.cardHeader}>
                                    <div style={styles.carInfo}>
                    <span style={styles.carName}>
                      {item.carMake} {item.carModel}
                    </span>
                                        <span style={styles.carYear}>{item.carYear}</span>
                                    </div>
                                    <span
                                        style={{
                                            ...styles.statusBadge,
                                            color: cfg.color,
                                            background: cfg.bg,
                                            border: `1px solid ${cfg.color}`,
                                        }}
                                    >
                    {cfg.label}
                  </span>
                                </div>

                                <div style={styles.cardDate}>{formatDate(item.createdAt)}</div>

                                {/* ── Expanded details ── */}
                                {isSelected && (
                                    <div style={styles.details}>
                                        <hr style={styles.divider} />
                                        <p style={styles.detailLabel}>Analizės rezultatas:</p>
                                        <p style={styles.detailValue}>
                                            {item.analysisResult || "Nėra rezultato"}
                                        </p>
                                        <p style={styles.detailLabel}>Vartotojas:</p>
                                        <p style={styles.detailValue}>{item.userId}</p>
                                    </div>
                                )}

                                <div style={styles.expandHint}>
                                    {isSelected ? "▲ Suskleisti" : "▼ Plėsti"}
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}
        </div>
    );
}

const styles = {
    container: {
        maxWidth: 680,
        margin: "2rem auto",
        padding: "2rem",
        fontFamily: "sans-serif",
        background: "#fff",
        borderRadius: 12,
        boxShadow: "0 2px 16px rgba(0,0,0,0.1)",
    },
    heading: {
        fontSize: "1.4rem",
        marginBottom: "1.2rem",
        color: "#1a1a2e",
    },
    loading: {
        textAlign: "center",
        padding: "2rem",
        color: "#888",
    },
    error: {
        padding: "1rem",
        background: "#fff0f0",
        color: "#842029",
        borderRadius: 8,
    },
    empty: {
        color: "#888",
        textAlign: "center",
    },
    list: {
        display: "flex",
        flexDirection: "column",
        gap: "0.75rem",
    },
    card: {
        padding: "1rem",
        borderRadius: 10,
        cursor: "pointer",
        transition: "box-shadow 0.2s",
        background: "#fafafa",
    },
    cardHeader: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginBottom: "0.3rem",
    },
    carInfo: {
        display: "flex",
        alignItems: "center",
        gap: "0.5rem",
    },
    carName: {
        fontWeight: 700,
        fontSize: "1rem",
        color: "#1a1a2e",
    },
    carYear: {
        fontSize: "0.85rem",
        color: "#888",
        background: "#eee",
        padding: "0.1rem 0.4rem",
        borderRadius: 4,
    },
    statusBadge: {
        fontSize: "0.75rem",
        fontWeight: 700,
        padding: "0.2rem 0.6rem",
        borderRadius: 20,
    },
    cardDate: {
        fontSize: "0.8rem",
        color: "#aaa",
    },
    details: {
        marginTop: "0.75rem",
    },
    divider: {
        border: "none",
        borderTop: "1px solid #eee",
        marginBottom: "0.75rem",
    },
    detailLabel: {
        fontSize: "0.8rem",
        color: "#888",
        margin: "0.3rem 0 0.1rem",
        fontWeight: 600,
    },
    detailValue: {
        fontSize: "0.9rem",
        color: "#333",
        margin: 0,
    },
    expandHint: {
        fontSize: "0.75rem",
        color: "#aaa",
        marginTop: "0.4rem",
        textAlign: "right",
    },
};