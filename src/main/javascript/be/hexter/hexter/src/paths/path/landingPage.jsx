import React, { useState, useEffect, useRef } from 'react';
import './SlotSpinner.css';
import { connect } from "react-redux";
import useCheckAuthenticationToken from "../../hooks/useCheckAuthenticationToken";

const mapStateToProps = ({ state }) => ({
  csrfToken: state.cookie.csrfToken,
  fingerprint: state.fingerprint,
  authenticationToken: state.cookie["authentication-token"],
});

const mapDispatchToProps = (dispatch) => ({});

const REEL_ITEMS = ['🎰', '💎', '🚀', '⭐', '🔥', '🎉', '👑'];

function LandingPage({ csrfToken, fingerprint, authenticationToken, onComplete, disabled = false }) {
  useCheckAuthenticationToken(csrfToken, fingerprint, authenticationToken);
const [reels, setReels] = useState([0, 0, 0]);
  
  // 3. Destructure BOTH 'isSpinning' and 'setIsSpinning' from useState
  const [isSpinning, setIsSpinning] = useState(false);
  
  const spinTimerRef = useRef(null);

  const handleSpin = () => {
    if (isSpinning || disabled) return;

    setIsSpinning(true);
    const duration = 2500; // Spin duration in ms
    const interval = 50;   // Reel shuffle speed

    const spinInterval = setInterval(() => {
      setReels([
        Math.floor(Math.random() * REEL_ITEMS.length),
        Math.floor(Math.random() * REEL_ITEMS.length),
        Math.floor(Math.random() * REEL_ITEMS.length),
      ]);
    }, interval);

    spinTimerRef.current = setTimeout(() => {
      clearInterval(spinInterval);
      
      // Final result outcome
      const finalResult = [1, 1, 1]; // 💎 💎 💎
      setReels(finalResult);
      setIsSpinning(false);

      if (onComplete) {
        onComplete({ success: true, reward: 'Daily Bonus Unlocked!' });
      }
    }, duration);
  };

  return (
    <div className={`slot-container ${isSpinning ? 'spinning' : ''}`}>
      <div className="slot-machine">
        <div className="reel-frame">
          {reels.map((itemIndex, i) => (
            <div key={i} className="reel">
              <span className="symbol">{REEL_ITEMS[itemIndex]}</span>
            </div>
          ))}
        </div>

        <button 
          className="spin-btn" 
          onClick={handleSpin} 
          disabled={isSpinning || disabled}
        >
          {isSpinning ? 'Spinning...' : 'SPIN!'}
        </button>
      </div>
    </div>
  );
};

export default connect(mapStateToProps, mapDispatchToProps)(LandingPage);
