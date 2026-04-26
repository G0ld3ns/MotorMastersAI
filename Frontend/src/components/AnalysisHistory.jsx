import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";


export default function AnalysisHistory() {
    const navigate = useNavigate();
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selected, setSelected] = useState(null);
    const [error, setError] = useState(null);
    const [downloadingPdfId, setDownloadingPdfId] = useState(null);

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
                }))
            .sort((a, b) => getDateValue(b.createdAt) - getDateValue(a.createdAt));
                setHistory(mapped);
            } catch (err) {
                setError(`Nepavyko gauti istorijos: ${err.message}`);
            } finally {
                setLoading(false);
            }
        };

        fetchHistory();
    }, []);

    const getDateValue = (dateVal) => {
        if (!dateVal) return 0;

        const d = Array.isArray(dateVal)
            ? new Date(
                dateVal[0],
                dateVal[1] - 1,
                dateVal[2],
                dateVal[3] ?? 0,
                dateVal[4] ?? 0,
                dateVal[5] ?? 0
            )
            : new Date(dateVal);

        return Number.isNaN(d.getTime()) ? 0 : d.getTime();
    };

    const downloadPdf = async (analysisId) => {
        setDownloadingPdfId(analysisId);
        setError("");

        try {
            const response = await fetch(`http://localhost:8080/analysis/${analysisId}/pdf`);

            if (!response.ok) {
                throw new Error(`PDF generavimo klaida: ${response.status}`);
            }

            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);

            const link = document.createElement("a");
            link.href = url;
            link.download = `ataskaita-${analysisId}.pdf`;

            document.body.appendChild(link);
            link.click();
            link.remove();

            window.URL.revokeObjectURL(url);
        } catch (err) {
            setError(`Nepavyko atsisiųsti PDF: ${err.message}`);
        } finally {
            setDownloadingPdfId(null);
        }
    };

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

                                </div>

                                <div style={styles.cardDate}>{formatDate(item.createdAt)}</div>

                                {/* ── Expanded details ── */}
                                {isSelected && (
                                    <div style={styles.details}>
                                        <hr style={styles.divider} />
                                        <p style={styles.detailLabel}>Analizės rezultatas:</p>
                                        <p style={styles.detailValue}>
                                            {Array.isArray(item.analysisResult)
                                                ? item.analysisResult.map((d) => d.type || d.name || JSON.stringify(d)).join(", ")
                                                : item.analysisResult || "Nėra rezultato"}
                                        </p>
                                        <p style={styles.detailLabel}>Vartotojas:</p>
                                        <p style={styles.detailValue}>{item.userId}</p>
                                        <div style={styles.actionButtons}>
                                            <button
                                                style={styles.actionButton}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    localStorage.setItem("lastRequestId", item.id);
                                                    navigate(`/price/${item.id}`);
                                                }}
                                            >
                                                Kainos analizė
                                            </button>

                                            <button
                                                style={styles.actionButton}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    localStorage.setItem("lastRequestId", item.id);
                                                    navigate(`/defects/${item.id}`);
                                                }}
                                            >
                                                Defektų poveikis
                                            </button>

                                            <button
                                                style={styles.actionButton}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    localStorage.setItem("lastRequestId", item.id);
                                                    navigate(`/scenarios/${item.id}`);
                                                }}
                                            >
                                                ROI skaičiavimas
                                            </button>
                                            <button
                                                style={{
                                                    ...styles.actionButton,
                                                    ...styles.downloadButton,
                                                    ...(downloadingPdfId === item.id ? styles.disabledButton : {})
                                                }}
                                                disabled={downloadingPdfId === item.id}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    downloadPdf(item.id);
                                                }}
                                            >
                                                {downloadingPdfId === item.id ? "Generuojamas PDF..." : "Atsisiųsti PDF"}
                                            </button>
                                        </div>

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

    actionButtons: {
        display: "flex",
        gap: "0.5rem",
        marginTop: "1rem",
        flexWrap: "wrap",
    },
    actionButton: {
        border: "none",
        background: "#0d6efd",
        color: "#fff",
        padding: "0.45rem 0.75rem",
        borderRadius: 6,
        fontSize: "0.85rem",
        cursor: "pointer",
        fontWeight: 600,
    },
    downloadButton: {
        background: "#198754",
    },
    disabledButton: {
        opacity: 0.65,
        cursor: "not-allowed",
    },
};