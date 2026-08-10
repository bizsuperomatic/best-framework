import React, { useEffect, useState } from "react";

const EMPTY_BOARD = Array(9).fill("❔");

function SlotPage() {
  const [versions, setVersions] = useState([]);
  const [selectedVersion, setSelectedVersion] = useState(null);
  const [board, setBoard] = useState(EMPTY_BOARD);
  const [bet, setBet] = useState(10);
  const [isSpinning, setIsSpinning] = useState(false);
  const [result, setResult] = useState(null);

  useEffect(() => {
    fetch("/api/slot/versions")
      .then((response) => response.json())
      .then((data) => {
        setVersions(data);
        if (data.length > 0) {
          setSelectedVersion(data[0]);
        }
      })
      .catch(() => {
        setVersions([]);
      });
  }, []);

  const handleSpin = async () => {
    if (!selectedVersion || isSpinning) {
      return;
    }

    setIsSpinning(true);
    setResult(null);

    try {
      const response = await fetch("/api/slot/spin", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          versionId: selectedVersion.id,
          bet: Number(bet),
        }),
      });

      const data = await response.json();
      if (!response.ok) {
        throw new Error(typeof data === "string" ? data : "Spin failed");
      }

      setBoard(data.board);
      setResult({
        win: data.win,
        payout: data.payout,
        message: data.message,
        versionName: data.versionName,
      });
    } catch (error) {
      setResult({
        win: false,
        payout: 0,
        message: error.message || "Unable to spin the reels.",
        versionName: selectedVersion?.name,
      });
    } finally {
      setIsSpinning(false);
    }
  };

  if (!selectedVersion && versions.length === 0) {
    return (
      <div className="slot-page">
        <div className="slot-container">
          <div className="slot-picker">
            <h2>Choose a slot</h2>
            <p>Loading game versions...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="slot-page">
      <div className="slot-container">
        <aside className="slot-picker">
          <h2>Pick a game</h2>
          <div className="slot-version-grid">
            {versions.map((version) => (
              <button
                key={version.id}
                className={`slot-version-option ${selectedVersion?.id === version.id ? "active" : ""}`}
                type="button"
                onClick={() => setSelectedVersion(version)}
              >
                <div className="slot-version-topline">
                  <span>{version.name}</span>
                  <span className="slot-version-icon">{version.icon}</span>
                </div>
                <div className="slot-version-description">{version.description}</div>
              </button>
            ))}
          </div>
        </aside>

        <section className="slot-machine">
          <div className="slot-machine-header">
            <h2>{selectedVersion?.name ?? "Slot machine"}</h2>
            <p>9 dice layout • 3x3 board</p>
          </div>

          <div className="slot-board">
            {board.map((cell, index) => (
              <div key={`${cell}-${index}`} className="slot-cell">
                {cell}
              </div>
            ))}
          </div>

          <div className="slot-controls">
            <label htmlFor="slot-bet">Bet</label>
            <input
              id="slot-bet"
              type="number"
              min="1"
              step="1"
              value={bet}
              onChange={(event) => setBet(event.target.value)}
            />
            <button
              className="slot-spin-button"
              type="button"
              onClick={handleSpin}
              disabled={isSpinning}
            >
              {isSpinning ? "Spinning..." : "Spin"}
            </button>
          </div>

          {result && (
            <div className="slot-result">
              <strong>{result.versionName}</strong>
              <div>
                {result.win ? "Winner!" : "Try again!"} {result.message}
              </div>
              <div>Payout: {result.payout}</div>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}

export default SlotPage;
