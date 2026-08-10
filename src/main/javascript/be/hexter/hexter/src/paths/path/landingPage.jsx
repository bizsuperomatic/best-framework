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

function LandingPage({ csrfToken, fingerprint, authenticationToken }) {
  useCheckAuthenticationToken(csrfToken, fingerprint, authenticationToken);

  return (
    <div className="casino-shell">
      <header className="casino-topbar">
        <div className="brand-block">
          <span className="brand-mark">H</span>
          <div>
            <div className="brand-name">Hexter</div>
            <small>Casino lounge</small>
          </div>
        </div>

        <nav className="casino-nav">
          <span>Top games</span>
          <span>Bonuses</span>
          <span>VIP</span>
        </nav>

        <div className="demo-credentials">
          <span>Demo login</span>
          <strong>login2 / password</strong>
        </div>
      </header>

      <main className="casino-hero">
        <section className="hero-copy">
          <div className="feature-pill">🚀 Neon jackpot</div>
          <h1>Spin for gold and chase the big win.</h1>
          <p>
            A polished casino-style slot experience inspired by premium gambling
            dashboards, built with a 3x3 gaming board and multiple slot themes.
          </p>

          <div className="action-row">
            <Link className="hero-button primary" to="/slot">
              Play now
            </Link>
            <Link className="hero-button secondary" to="/login">
              Demo login
            </Link>
          </div>

          <div className="stat-grid">
            <div>
              <strong>24/7</strong>
              <span>Live room</span>
            </div>
            <div>
              <strong>3x3</strong>
              <span>Lucky board</span>
            </div>
            <div>
              <strong>5+</strong>
              <span>Game modes</span>
            </div>
          </div>
        </section>

        <aside className="hero-panel">
          <div className="panel-header">
            <span>Lucky draw</span>
            <span className="online-dot">● online</span>
          </div>

          <div className="jackpot-box">
            <small>jackpot</small>
            <strong>24,580</strong>
            <span>credits</span>
          </div>

          <div className="mini-board">
            <span>💎</span>
            <span>7</span>
            <span>⭐</span>
            <span>💰</span>
            <span>🎰</span>
            <span>👑</span>
            <span>🔥</span>
            <span>🎉</span>
            <span>🍒</span>
          </div>
        </aside>
      </main>
    </div>
  );
}

export default connect(mapStateToProps, mapDispatchToProps)(LandingPage);
