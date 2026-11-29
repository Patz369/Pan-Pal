import appleBlossom from './art/apple-blossom.webp';
import cornflower from './art/cornflower.webp';
import harvest from './art/autumn-harvest.webp';
import juniper from './art/frosted-juniper.webp';
import rosemary from './art/engraved-rosemary.webp';

const maple = 'M1 0 7-3 4-7 9-6 10-11 14-8 18-13 19-8 25-10 23-5 30-4 24 0 27 4 20 4 18 9 13 5 9 9 7 4Z';

function Cornflower() {
  return (
    <g strokeWidth=".55" stroke="#204e87">
      {[0, 45, 90, 135, 180, 225, 270, 315].map((angle) => (
        <g key={angle} transform={`rotate(${angle})`}>
          <path d="M-1-3C-5-8-1-14 1-11c4 3 2 6 0 9Z" fill={angle % 90 === 0 ? '#4f86b9' : '#77a7d0'} />
          <path d="M0-4 1-9" stroke="#c4d6e9" opacity=".8" />
        </g>
      ))}
      <circle r="2.8" fill="#d69c29" stroke="#745512" />
    </g>
  );
}

function Snowflake() {
  return (
    <>
      {[0, 60, 120, 180, 240, 300].map((angle) => (
        <path key={angle} transform={`rotate(${angle})`} d="M0 0v-12m-3 2.5 3 2.8 3-2.8m-4.7-3L0-11l1.7-1.5" />
      ))}
      <circle r="1.7" fill="currentColor" />
    </>
  );
}

function Frost() {
  return (
    <>
      <path d="M3 99Q10 52 38 34Q66 13 118 7M10 75Q19 68 30 66M15 60 7 42M22 48Q36 49 48 58M33 37Q30 22 20 12M45 29Q64 33 73 45M57 22 56 6M68 17 81 29M80 13l7-9M94 10l11 8" />
      <g strokeWidth=".62">
        <path d="m7 85 11-5m-9 0-5-11m8 1 5-1m2-2 7 4m-11-9 6-2m-9-6-5-2m3-4 3-5m5 12 11 2m-10-6-2-8m6 7 3-6m2 4 7-4m-3 5 5 7m-1-7 9 1m-3 2 7-1m-4 4 2 5m-9-26 7 3m-10-6 3-8m-7 0-6-2m5-1 1-7m-4 2-6-2m14 17 7-3m-1 7 7 3m-4-5 10-1m-3 3 3 7m2-6 7-1m-2 4 8-1m-7 2 3 6m-1-19-2-8m3 5 4-7m-4 3-4-4m16 8 4-4m0 6 6 1m-4 1 1 5m2-3 5 1m6-14 3-6m6 6 4-3m0 3 7 1m-4 1 2 4m1-3 6 1" />
        <path d="M5 94Q5 81 1 76M11 78 22 72m-4-9 8-6m3-15 5-11m10 1 8 5m-2-14 4-11m18 5 11 9M8 83l6 2" stroke="#7babcb" />
      </g>
    </>
  );
}

function MapleSprig() {
  const leaves = [[13, 66, -58, .75], [27, 41, -102, .9], [45, 25, -25, .85], [65, 17, -68, .7], [83, 11, -12, .75]];
  const palette = ['#be602e', '#d68a3a', '#eab363'];
  return (
    <>
      <path d="M4 94Q10 41 60 19Q79 10 113 8M24 50Q38 37 46 25M56 21q3-10 9-15" />
      {leaves.map(([x, y, angle, size], index) => (
        <g key={x} transform={`translate(${x} ${y}) rotate(${angle}) scale(${size})`}>
          <path d={maple} fill={palette[index % palette.length]} strokeWidth=".65" />
          <path d="M0 0 23-4M9-1l8-8m-2 7 4 5m-8-4 2-4" stroke="#80421f" strokeWidth=".52" />
        </g>
      ))}
    </>
  );
}

function LeafSprig({ summer }) {
  const leaves = [[14, 57, -70], [34, 35, -40], [55, 21, -73], [76, 14, -18], [89, 11, -49]];
  return (
    <>
      <path d="M4 96Q13 42 46 25Q68 13 114 8M22 46Q17 30 12 25M51 24Q58 39 72 43" />
      {leaves.map(([x, y, angle], index) => (
        <g key={x} transform={`translate(${x} ${y}) rotate(${angle})`}>
          <path d="M0 0Q7-12 23-3Q13 8 0 0Z" fill={index % 2 ? '#b0bd78' : '#8fa45b'} strokeWidth=".55" />
          <path d="M1 0q8-3 17-3" strokeWidth=".55" />
        </g>
      ))}
      {summer && (
        <g transform="translate(71 42) scale(.72)"><Cornflower /></g>
      )}
    </>
  );
}

const borderSprigs = {
  SPRING: ['top-right', 'bottom-left', 'bottom-right'],
  SUMMER: ['top-left', 'bottom-left'],
  AUTUMN: ['top-left', 'top-right', 'bottom-left'],
  WINTER: ['top-left', 'top-right', 'bottom-right'],
};

const cornerTransforms = {
  'top-right': 'translate(120 0) scale(-1 1)',
  'bottom-left': 'translate(0 103) scale(1 -1)',
  'bottom-right': 'translate(120 103) scale(-1 -1)',
};

function BorderSprig({ theme, corner }) {
  return (
    <svg className={`pot-paper-art pot-edge-sprig pot-edge-sprig--${corner}`} viewBox="0 0 120 103"
      fill="none" stroke="currentColor" strokeLinecap="round">
      <g transform={cornerTransforms[corner]}>
        {theme === 'WINTER' && <Frost />}
        {theme === 'AUTUMN' && <MapleSprig />}
        {(theme === 'SUMMER' || theme === 'SPRING') && <LeafSprig summer={theme === 'SUMMER'} />}
      </g>
    </svg>
  );
}

export function PaperAccent({ theme }) {
  return (
    <div className="pot-paper-accent" aria-hidden="true">
      {theme === 'CLASSIC' ? (
        <img className="pot-paper-art pot-engraving" src={rosemary} alt="" />
      ) : (
        <svg className="pot-paper-art" viewBox="-15 -15 30 30" fill="none" stroke="currentColor"
          strokeWidth="1.18" strokeLinecap="round" strokeLinejoin="round">
          {theme === 'WINTER' && <Snowflake />}
          {theme === 'SUMMER' && <Cornflower />}
          {theme === 'AUTUMN' && <path d={maple} transform="translate(0 12) rotate(-75) scale(.84)"
            fill="#dd842e" stroke="#a64f26" />}
          {theme === 'SPRING' && (
            <>
              <path d="M0 13Q2 4-1-5m1 6Q2-3 8-7" />
              <path d="M0 1Q-11 0-10-11Q-1-10 0 1Z" fill="#a5b964" />
              <path d="M1 2Q1-8 11-10Q12-2 1 2Z" fill="#829d4b" />
              <path d="m-2-2-5-6m11 6 5-5" stroke="#d5e1a5" strokeWidth=".7" />
            </>
          )}
        </svg>
      )}
    </div>
  );
}

const illustrations = {
  SPRING: appleBlossom,
  SUMMER: cornflower,
  AUTUMN: harvest,
  WINTER: juniper,
};

export function PaperNoteIllustration({ theme }) {
  if (theme !== 'AUTUMN' && theme !== 'WINTER') return null;
  return <img className="pot-paper-art pot-note-vignette" src={illustrations[theme]} alt="" />;
}

export default function PaperOrnament({ theme }) {
  if (theme === 'CLASSIC') {
    return (
      <svg className="pot-classic-frame pot-paper-art" viewBox="0 0 800 1100" preserveAspectRatio="none"
        fill="none" stroke="currentColor" aria-hidden="true">
        <path d="M24 2H776Q778 20 798 23V1077Q778 1080 776 1098H24Q22 1080 2 1077V23Q22 20 24 2Z"
          strokeWidth="1.3" vectorEffect="non-scaling-stroke" />
        <path d="M28 7H772Q775 24 793 27V1073Q775 1076 772 1093H28Q25 1076 7 1073V27Q25 24 28 7Z"
          strokeWidth=".6" vectorEffect="non-scaling-stroke" />
      </svg>
    );
  }

  return (
    <div className="pot-ornaments" aria-hidden="true">
      {borderSprigs[theme].map((corner) => (
        <BorderSprig key={corner} theme={theme} corner={corner} />
      ))}
      {(theme === 'SPRING' || theme === 'SUMMER') && (
        <img className="pot-paper-art pot-vignette" src={illustrations[theme]} alt="" />
      )}
    </div>
  );
}
