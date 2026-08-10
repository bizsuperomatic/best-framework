import React, { useState, useEffect, useRef } from 'react';
import './SlotSpinner.css';
import { connect } from "react-redux";
import { Link } from "react-router-dom";
import useCheckAuthenticationToken from "../../hooks/useCheckAuthenticationToken";

const mapStateToProps = ({ state }) => ({
  csrfToken: state.cookie.csrfToken,
  fingerprint: state.fingerprint,
  authenticationToken: state.cookie["authentication-token"],
});

const mapDispatchToProps = () => ({});

const REEL_ITEMS = ['🎰', '💎', '🚀', '⭐', '🔥', '🎉', '👑'];

function LandingPage({ csrfToken, fingerprint, authenticationToken, onComplete, disabled = false }) {
  useCheckAuthenticationToken(csrfToken, fingerprint, authenticationToken);

  return (
    <div className="landing-page-shell">
      <div className="landing-page-card">
        <span className="landing-page-badge">Hexter Arcade</span>
        <h1>Welcome to the casino lobby</h1>
        <p>
          Pick a slot version, spin the reels, and chase the biggest payout on a
          full 3x3 board.
        </p>
        <Link className="primary-button" to="/slot">
          Play slot machine
        </Link>
      </div>
    </div>
  );
}

export default connect(mapStateToProps, mapDispatchToProps)(LandingPage);
