import './ChefMascot.css';

function ThinkingPose() {
  return (
    <g className="chef-ponder">
      <g fill="#fff1d4" strokeWidth="1.8">
        <ellipse cx="57" cy="61" rx="5.3" ry="6.4" />
        <ellipse cx="78" cy="58" rx="5.3" ry="6.4" />
      </g>
      <g className="chef-gaze" fill="#321116" stroke="none">
        <ellipse cx="58.5" cy="59.5" rx="2.8" ry="3.7" />
        <ellipse cx="79.5" cy="56.5" rx="2.8" ry="3.7" />
      </g>
      <g fill="none" strokeWidth="2.8">
        <path d="M51 53q4-1 8 1" />
        <path className="chef-brow" d="M73 49q4-5 10-3" />
        <path className="chef-pout" d="M64 76q4 1 7-2 2-1 5 1l-3 2 3 1q-3 3-7 1" />
      </g>
      <g className="chef-chin-arm">
        <path d="M99 77q13 13 3 18-6 3-14-4" fill="none" stroke="#ef552e" strokeWidth="6" />
        <g fill="#ffebc5" strokeWidth="2.5">
          <path d="M88 81q4-3 6 0 2 2 0 6 5 4 3 8-2 5-9 4l-7-2q-4-1-3-5-3-2-1-5l6-3Z" />
          <path className="chef-index" d="M87 90q-5-4-13-7-5-2-4-5 1-3 5-2l14 7" />
          <path d="m79 88 6 3m-6 2 5 2" fill="none" strokeWidth="1.5" />
        </g>
      </g>
    </g>
  );
}

function ThoughtBubble() {
  return (
    <g>
      <g fill="#fff1d4" stroke="#aa784c" strokeWidth="1.5">
        <circle className="thought-dot" cx="105" cy="32" r="2.4" />
        <circle className="thought-dot" cx="112" cy="28" r="3.4" />
        <circle className="thought-dot" cx="119" cy="23" r="4.4" />
      </g>
      <g className="thought-bubble">
        <g className="thought-float">
          <ellipse cx="150" cy="10" rx="33" ry="21" fill="#fff1d4" stroke="#aa784c" strokeWidth="1.8" />
          <g transform="translate(150 10)" strokeWidth="1.8">
            <g className="thought-food thought-onion" stroke="#733b45">
              <path d="M-2-9l-3-6 5 3 4-4-1 8C4-4 12-2 12 5c0 11-22 12-24 2C-13 0-5-4-2-9Z" fill="#d99099" />
              <path d="M-2-6Q-10 4-4 10M2-6q6 9 2 16m-6 3-2 2m4-2 1 2" fill="none" />
            </g>
            <g className="thought-food thought-lemon" stroke="#816029">
              <path d="M-14 3c-1-5 4-4 6-7C-2-12 8-12 12-7c2 2 5 0 5 4 0 3-3 4-4 6C7 12-5 14-10 8c-2-2-5-1-4-5Z" fill="#f3c947" />
              <path d="M9-8q-8 0-10-8 8-1 10 8Z" fill="#759b54" />
              <path d="m-8 2 1-2m2 5 1-1" fill="none" />
            </g>
            <g className="thought-food thought-basil" stroke="#375338">
              <path d="M0 5Q-15 5-15-9-3-11 0 5Z" fill="#80ae60" />
              <path d="M1 1Q-5-10 4-16q9 10-3 17Z" fill="#679657" />
              <path d="M0 9Q2-5 16-6q1 14-16 15Z" fill="#50925c" />
              <path d="M-3 15 3-10M0 6-10-5m9 15L11-1" fill="none" />
            </g>
          </g>
        </g>
      </g>
    </g>
  );
}

export default function ChefMascot({ thinking = false }) {
  return (
    <svg className={thinking ? 'thinking-chef' : 'approved-chef'}
      viewBox={thinking ? '0 -16 190 130' : '0 0 146 116'}
      width={thinking ? 132 : 116} height={thinking ? 90 : 92}
      stroke="#281017" strokeWidth="3.2" strokeLinecap="round" strokeLinejoin="round"
      aria-hidden="true" focusable="false">
      <use href="/pan-pal.svg#chef-body" />
      <ThinkingPose />
      {thinking ? <ThoughtBubble /> : (
        <g className="chef-approval">
          <use href="/pan-pal.svg#chef-smile" />
          <use className="chef-thumb" href="/pan-pal.svg#thumbs-up" />
        </g>
      )}
    </svg>
  );
}
