import { useState } from "react";

const SEVERITY_CONFIG = {
    HIGH:   { label: "Aukštas",   color: "#dc3545", bg: "#fff5f5" },
    MEDIUM: { label: "Vidutinis", color: "#fd7e14", bg: "#fff8f0" },
    LOW:    { label: "Žemas",     color: "#198754", bg: "#f0fff4" },
};

const DEFECT_LABELS = {
    rust:               "Rūdys / Korozija",
    dent:               "Įlenkimas",
    scratch:            "Įbrėžimas",
    crack:              "Įtrūkimas",
    paint_damage:       "Dažų pažeidimas",
    windshield_damage:  "Priekinio stiklo pažeidimas",
    tire_wear:          "Padangų susidėvėjimas",
    engine_issue:       "Variklio problema",
    transmission_issue: "Pavarų dėžės problema",
    interior_damage:    "Salono pažeidimas",
};

export default function TextAnalysis() {
    const [text, setText] = useState("");
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const handleAnalyze = async () => {
        if (!text.trim()) return;

        setLoading(true);
        setError(null);
        setResult(null);

        try {
            const response = await fetch("http://localhost:8080/text/defects", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ text }),
            });

            if (!response.ok) {
                throw new Error(`Serverio klaida: ${response.status}`);
            }

            const data = await response.json();
            setResult(data);
        } catch (err) {
            setError(err.message || "Nepavyko susisiekti su serveriu.");
        } finally {
            setLoading(false);
        }
    };

    const handleKeyDown = (e) => {
        if (e.key === "Enter" && e.ctrlKey) handleAnalyze();
    };

    return (
        <div style={styles.container}>
            <h2 style={styles.heading}>🔍 Defektų aptikimas iš skelbimo teksto</h2>

            {/* ── Text input ── */}
            <label style={styles.label} htmlFor="listing-text">
                Skelbimo aprašymas
            </label>
            <textarea
                id="listing-text"
                style={styles.textarea}
                placeholder="Įveskite skelbimo tekstą... (pvz.: Automobilis su rūdimis, yra įbrėžimų)"
                value={text}
                onChange={(e) => setText(e.target.value)}
                onKeyDown={handleKeyDown}
                rows={6}
                maxLength={5000}
                disabled={loading}
            />
            <div style={styles.hint}>
                {text.length}/5000 simbolių &nbsp;·&nbsp; Ctrl+Enter — analizuoti
            </div>

            {/* ── Analyze button ── */}
            <button
                style={{
                    ...styles.button,
                    ...(loading || !text.trim() ? styles.buttonDisabled : {}),
                }}
                onClick={handleAnalyze}
                disabled={loading || !text.trim()}
            >
                {loading ? "Analizuojama..." : "Analizuoti"}
            </button>

            {/* ── Error ── */}
            {error && <div style={styles.error}>⚠️ {error}</div>}

            {/* ── Results ── */}
            {result && (
                <div style={styles.resultBox}>
                    {result.totalFound === 0 ? (
                        <p style={styles.noDefects}>✅ Defektų nerasta.</p>
                    ) : (
                        <>
                            <p style={styles.resultCount}>
                                Rasta defektų: <strong>{result.totalFound}</strong>
                            </p>
                            <ul style={styles.defectList}>
                                {result.defects.map((defect, i) => {
                                    const cfg = SEVERITY_CONFIG[defect.severity] || SEVERITY_CONFIG.LOW;
                                    return (
                                        <li key={i} style={{ ...styles.defectItem, background: cfg.bg }}>
                                            <div style={styles.defectTop}>
                        <span style={styles.defectName}>
                          {DEFECT_LABELS[defect.type] || defect.type}
                        </span>
                                                <span
                                                    style={{
                                                        ...styles.severityBadge,
                                                        color: cfg.color,
                                                        border: `1px solid ${cfg.color}`,
                                                    }}
                                                >
                          {cfg.label}
                        </span>
                                            </div>
                                            <div style={styles.matchedPhrase}>
                                                Aptikta frazė: <em>„{defect.matchedPhrase}"</em>
                                            </div>
                                        </li>
                                    );
                                })}
                            </ul>
                        </>
                    )}
                </div>
            )}
        </div>
    );
}

// ── Inline styles ──────────────────────────────────────────────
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
    label: {
        display: "block",
        fontWeight: 600,
        marginBottom: "0.4rem",
        color: "#333",
    },
    textarea: {
        width: "100%",
        padding: "0.75rem",
        fontSize: "0.95rem",
        border: "1px solid #ccc",
        borderRadius: 8,
        resize: "vertical",
        outline: "none",
        boxSizing: "border-box",
        transition: "border-color 0.2s",
    },
    hint: {
        fontSize: "0.78rem",
        color: "#888",
        marginTop: "0.3rem",
        marginBottom: "0.8rem",
        textAlign: "right",
    },
    button: {
        padding: "0.65rem 1.8rem",
        fontSize: "1rem",
        fontWeight: 600,
        background: "#1a1a2e",
        color: "#fff",
        border: "none",
        borderRadius: 8,
        cursor: "pointer",
        transition: "background 0.2s",
    },
    buttonDisabled: {
        background: "#aaa",
        cursor: "not-allowed",
    },
    error: {
        marginTop: "1rem",
        padding: "0.75rem 1rem",
        background: "#fff0f0",
        border: "1px solid #f5c6cb",
        borderRadius: 8,
        color: "#842029",
    },
    resultBox: {
        marginTop: "1.5rem",
    },
    noDefects: {
        color: "#198754",
        fontWeight: 600,
        fontSize: "1rem",
    },
    resultCount: {
        marginBottom: "0.75rem",
        color: "#555",
    },
    defectList: {
        listStyle: "none",
        padding: 0,
        margin: 0,
        display: "flex",
        flexDirection: "column",
        gap: "0.6rem",
    },
    defectItem: {
        padding: "0.75rem 1rem",
        borderRadius: 8,
        border: "1px solid #e0e0e0",
    },
    defectTop: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginBottom: "0.25rem",
    },
    defectName: {
        fontWeight: 600,
        fontSize: "0.95rem",
        color: "#1a1a2e",
    },
    severityBadge: {
        fontSize: "0.75rem",
        fontWeight: 700,
        padding: "0.2rem 0.6rem",
        borderRadius: 20,
        background: "transparent",
    },
    matchedPhrase: {
        fontSize: "0.82rem",
        color: "#666",
    },
};