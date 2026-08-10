import React from "react";
import { connect } from "react-redux";
import { Link } from "react-router-dom";
import useCheckAuthenticationToken from "../../hooks/useCheckAuthenticationToken";

const mapStateToProps = ({ state }) => ({
  csrfToken: state.cookie.csrfToken,
  fingerprint: state.fingerprint,
  authenticationToken: state.cookie["authentication-token"],
});

const mapDispatchToProps = () => ({});

const featureArt = "/rsc/3y8g7hbcxwpurnd5.jpg";

const liveGameButtons = [
  { id: 15, name: "Always Hot", group: "Gaminator", src: "/rsc/3y8g7hbcxwpurnd5.jpg" },
  { id: 4, name: "Bananas Go Bahamas", group: "Gaminator", src: "/rsc/85zrusg76a2mbhef.jpg" },
  { id: 9, name: "Beetle Mania", group: "Gaminator", src: "/rsc/mw4auyqtnzsp7c28.jpg" },
  { id: 2, name: "Book Of Ra", group: "Gaminator", src: "/rsc/b6v4d5etacnjh3yq.jpg" },
  { id: 13, name: "Dragon", group: "Gaminator", src: "/rsc/4g8bw2sch37nm6de.jpg" },
  { id: 18, name: "Lucky Lady", group: "Gaminator", src: "/rsc/f4hsq36k9vwtn5j8.jpg" },
];

function LandingPage({ csrfToken, fingerprint, authenticationToken }) {
  useCheckAuthenticationToken(csrfToken, fingerprint, authenticationToken);

  return (
    <div className="casino-shell">
      <header className="casino-topbar">
        <div className="brand-block">
          <img className="brand-mark" src="/rsc/85zrusg76a2mbhef.jpg" alt="Hexter brand" />
          <div>
            <div className="brand-name">Hexter</div>
            <small>Live demo</small>
          </div>
        </div>

        <div className="demo-credentials">
          <span>Demo login</span>
          <strong>login2 / password</strong>
        </div>
      </header>

      <main className="casino-hero">
        <section className="hero-copy">
          <div className="feature-pill">Static demo assets</div>
          <h1>Hexter game lobby</h1>
          <p>
            This build now uses the live demo graphics copied into the app static resources,
            replacing the earlier mock casino treatment with a cleaner asset-backed landing view.
          </p>

          <div className="action-row">
            <Link className="hero-button primary" to="/slot">
              Open slot
            </Link>
            <Link className="hero-button secondary" to="/login">
              Sign in
            </Link>
          </div>

          <div className="stat-grid">
            <div>
              <strong>1</strong>
              <span>Demo source</span>
            </div>
            <div>
              <strong>24/7</strong>
              <span>Game access</span>
            </div>
            <div>
              <strong>static</strong>
              <span>Assets</span>
            </div>
          </div>
        </section>

        <aside className="hero-panel">
          <div className="art-card">
            <img src={featureArt} alt="Live demo game art" />
          </div>
        </aside>
      </main>

      <section className="demo-game-section">
        <div className="demo-game-header">
          <div>
            <span className="feature-pill small">Demo buttons</span>
            <h2>Featured games</h2>
          </div>
          <span className="demo-game-count">{liveGameButtons.length} live assets</span>
        </div>

        <div className="demo-game-grid">
          {liveGameButtons.map((game) => (
            <div key={game.id} className="demo-game-card">
              <img src={game.src} alt={game.name} className="demo-game-image" />
              <div className="demo-game-meta">
                <strong>{game.name}</strong>
                <small>{game.group}</small>
              </div>
              <button type="button" className="demo-game-button">
                Play
              </button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

export default connect(mapStateToProps, mapDispatchToProps)(LandingPage);
