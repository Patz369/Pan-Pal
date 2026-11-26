import './SideArt.css';

// Dekoration i de tomma ytorna på breda skärmar: köket till vänster, gästerna till höger.
// Samma stil som Pot Patrol-grytan. Animationerna styrs av data-motion på <html> (MotionToggle).
function SideArt() {
  return (
    <>
      <div className="side-art side-art--left" aria-hidden="true">
        <svg viewBox="0 0 240 600" focusable="false">
          {/* Kock 1 rör i grytan */}
          <g className="sa-chef sa-chef-stir">
            {/* slev bakom grytan, så att den ser ut att vara nere i den */}
            <g className="sa-stir"><path className="sa-ol sa-none" style={{ strokeWidth: 5 }} d="M126 184 L168 246" /></g>

            {/* grytan, i samma stil som Pot Patrol */}
            <path className="sa-ol sa-none" d="M125 216 H113 Q104 216 104 224 Q104 232 113 232 H125" />
            <path className="sa-ol sa-none" d="M215 216 H227 Q236 216 236 224 Q236 232 227 232 H215" />
            <path className="sa-ol sa-mint" d="M125 206 H215 V244 Q215 270 190 270 H150 Q125 270 125 244 Z" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 6 }} d="M119 206 H221" />
            <path className="sa-none" style={{ stroke: 'var(--sa-lime)', strokeWidth: 3, strokeLinecap: 'round' }} d="M134 214 H206" />
            <circle className="sa-ink" cx="158" cy="236" r="3" />
            <circle className="sa-ink" cx="182" cy="236" r="3" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M162 248 Q170 254 178 248" />

            {/* ånga */}
            <path className="sa-steam sa-steam-1" d="M150 194 q-6 -9 0 -18 q6 -9 0 -18" />
            <path className="sa-steam sa-steam-2" d="M170 192 q-6 -9 0 -18 q6 -9 0 -18" />
            <path className="sa-steam sa-steam-3" d="M190 194 q-6 -9 0 -18 q6 -9 0 -18" />

            {/* kocken */}
            <path className="sa-ol sa-mint" d="M30 290 Q30 222 70 222 Q110 222 110 290 Z" />
            <circle className="sa-ink" cx="70" cy="248" r="3" />
            <circle className="sa-ink" cx="70" cy="266" r="3" />
            <circle className="sa-ol sa-mint" cx="70" cy="186" r="30" />
            <circle className="sa-ink" cx="60" cy="183" r="3.5" />
            <circle className="sa-ink" cx="80" cy="183" r="3.5" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M60 196 Q70 204 80 196" />
            <path className="sa-ol sa-mint" d="M46 157 C34 157 32 135 47 132 C46 115 66 110 72 121 C80 108 101 115 96 132 C110 135 108 157 94 157 Z" />
            <rect className="sa-ol sa-mint" x="46" y="146" width="48" height="13" rx="4" />

            {/* armen framför grytan */}
            <g className="sa-stir">
              <path className="sa-arm-outline" d="M100 238 Q120 226 132 196" />
              <path className="sa-arm-fill" d="M100 238 Q120 226 132 196" />
            </g>
          </g>

          {/* Kock 2 vänder i stekpannan */}
          <g className="sa-chef sa-chef-pan">
            {/* maten som flyger */}
            <ellipse className="sa-ol sa-lime sa-flip-food" cx="196" cy="510" rx="17" ry="5" />

            <path className="sa-ol sa-mint" d="M30 590 Q30 522 70 522 Q110 522 110 590 Z" />
            <path className="sa-ol sa-lime" d="M56 524 L70 546 L84 524 Z" />
            <circle className="sa-ol sa-mint" cx="70" cy="486" r="30" />
            <circle className="sa-ink" cx="60" cy="483" r="3.5" />
            <circle className="sa-ink" cx="80" cy="483" r="3.5" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M58 494 Q70 506 82 494" />
            <path className="sa-ol sa-mint" d="M46 457 C34 457 32 435 47 432 C46 415 66 410 72 421 C80 408 101 415 96 432 C110 435 108 457 94 457 Z" />
            <rect className="sa-ol sa-mint" x="46" y="446" width="48" height="13" rx="4" />

            <g className="sa-pan-arm">
              <path className="sa-arm-outline" d="M100 538 Q118 540 140 532" />
              <path className="sa-arm-fill" d="M100 538 Q118 540 140 532" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 6 }} d="M140 531 L164 524" />
              <path className="sa-ol sa-mint" d="M162 520 H230 Q228 535 196 537 Q164 535 162 520 Z" />
            </g>
          </g>
        </svg>
      </div>
      <div className="side-art side-art--right" aria-hidden="true">
        <svg viewBox="0 0 240 600" focusable="false">
          {/* Skolbarn */}
          <g className="sa-diner sa-diner-child">
            <path className="sa-heart sa-heart-1 sa-lime sa-ol" style={{ strokeWidth: 2.5 }} d="M160 70 c-6 -8 -16 -2 -10 6 l10 10 l10 -10 c6 -8 -4 -14 -10 -6 Z" />
            <path className="sa-heart sa-heart-2 sa-lime sa-ol" style={{ strokeWidth: 2.5 }} d="M176 92 c-4 -6 -11 -1 -7 4 l7 7 l7 -7 c4 -5 -3 -10 -7 -4 Z" />
            <path className="sa-ol sa-mint" d="M82 164 Q82 128 110 128 Q138 128 138 164 Z" />
            <g className="sa-head">
              <circle className="sa-ol sa-lime" cx="85" cy="84" r="9" />
              <circle className="sa-ol sa-lime" cx="135" cy="84" r="9" />
              <circle className="sa-ol sa-mint" cx="110" cy="100" r="25" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M92 88 Q110 76 128 88" />
              <circle className="sa-ink" cx="101" cy="100" r="3" />
              <circle className="sa-ink" cx="119" cy="100" r="3" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M102 110 Q110 117 118 110" />
            </g>
            <rect className="sa-ol sa-mint" x="12" y="164" width="216" height="14" rx="7" />
            <ellipse className="sa-ol sa-plate" cx="128" cy="164" rx="34" ry="8" />
            <ellipse className="sa-lime" cx="128" cy="160" rx="16" ry="5" />
            <g className="sa-fork"><path className="sa-ol sa-none" style={{ strokeWidth: 3.5 }} d="M150 166 L150 146 M146 146 V138 M150 146 V138 M154 146 V138" /></g>
          </g>

          {/* Äldre matgäst */}
          <g className="sa-diner sa-diner-elder">
            <path className="sa-ol sa-mint" d="M76 356 Q76 314 110 314 Q144 314 144 356 Z" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M110 318 V354" />
            <g className="sa-head">
              <circle className="sa-ol sa-plate" cx="110" cy="254" r="11" />
              <circle className="sa-ol sa-mint" cx="110" cy="284" r="28" />
              <path className="sa-ol sa-plate" d="M84 278 Q86 256 110 256 Q134 256 136 278 Q124 268 110 268 Q96 268 84 278 Z" />
              <circle className="sa-ol sa-none" style={{ strokeWidth: 3 }} cx="100" cy="287" r="7" />
              <circle className="sa-ol sa-none" style={{ strokeWidth: 3 }} cx="120" cy="287" r="7" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M107 287 H113" />
              <circle className="sa-ink" cx="100" cy="287" r="2.5" />
              <circle className="sa-ink" cx="120" cy="287" r="2.5" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M101 300 Q110 307 119 300" />
            </g>
            <rect className="sa-ol sa-mint" x="12" y="356" width="216" height="14" rx="7" />
            <ellipse className="sa-ol sa-plate" cx="128" cy="356" rx="34" ry="8" />
            <ellipse className="sa-lime" cx="128" cy="352" rx="16" ry="5" />
            <g className="sa-fork"><path className="sa-ol sa-none" style={{ strokeWidth: 3.5 }} d="M150 358 L150 338 M146 338 V330 M150 338 V330 M154 338 V330" /></g>
          </g>

          {/* Galagäst */}
          <g className="sa-diner sa-diner-gala">
            <path className="sa-sparkle sa-sparkle-1 sa-lime" d="M168 440 L171 448 L179 451 L171 454 L168 462 L165 454 L157 451 L165 448 Z" />
            <path className="sa-sparkle sa-sparkle-2 sa-lime" d="M54 452 L56 457 L61 459 L56 461 L54 466 L52 461 L47 459 L52 457 Z" />
            <path className="sa-ol sa-mint" d="M76 556 Q76 514 110 514 Q144 514 144 556 Z" />
            <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M96 518 L110 546 L124 518" />
            <path className="sa-ink" d="M110 522 L96 514 V530 Z M110 522 L124 514 V530 Z" />
            <g className="sa-head">
              <circle className="sa-ol sa-mint" cx="110" cy="478" r="28" />
              <path className="sa-ol sa-ink" d="M83 472 Q86 448 112 450 Q136 452 137 472 Q120 460 104 464 Q92 466 83 472 Z" />
              <circle className="sa-ink" cx="100" cy="482" r="3.5" />
              <circle className="sa-ink" cx="120" cy="482" r="3.5" />
              <path className="sa-ol sa-none" style={{ strokeWidth: 3 }} d="M100 494 Q110 502 120 494" />
            </g>
            <rect className="sa-ol sa-mint" x="12" y="556" width="216" height="14" rx="7" />
            <ellipse className="sa-ol sa-plate" cx="128" cy="556" rx="34" ry="8" />
            <ellipse className="sa-lime" cx="128" cy="552" rx="16" ry="5" />
            <path className="sa-ol sa-plate" style={{ strokeWidth: 3 }} d="M190 520 H210 Q210 538 200 540 Q190 538 190 520 Z M200 540 V552 M192 553 H208" />
            <g className="sa-fork"><path className="sa-ol sa-none" style={{ strokeWidth: 3.5 }} d="M150 558 L150 538 M146 538 V530 M150 538 V530 M154 538 V530" /></g>
          </g>
        </svg>
      </div>
    </>
  );
}

export default SideArt;

