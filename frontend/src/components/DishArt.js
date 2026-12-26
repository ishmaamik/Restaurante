'use client';

import { useState } from 'react';

const PALETTES = [
  ['#e8a13a', '#b8442a'], ['#7c9a5e', '#2f5d46'], ['#e27d60', '#8c2f39'],
  ['#d9b26f', '#8a5a2b'], ['#6d8ea0', '#2d4a5e'], ['#c56b8a', '#6b2d4e'],
];

/** The dish photo, or a plate drawn from the dish name when there is none. */
export default function DishArt({ item }) {
  const [brokenUrl, setBrokenUrl] = useState(null);

  if (item.imageUrl && item.imageUrl !== brokenUrl) {
    // Managers can paste a URL from any host, which next/image would need listed in advance
    // eslint-disable-next-line @next/next/no-img-element
    return <img className="dish-art" src={item.imageUrl} alt={item.name} loading="lazy" onError={() => setBrokenUrl(item.imageUrl)} />;
  }

  const seed = [...item.name].reduce((sum, c) => sum + c.charCodeAt(0), 0);
  const [from, to] = PALETTES[seed % PALETTES.length];

  return (
    <div className="dish-art placeholder" style={{ background: `linear-gradient(135deg, ${from}, ${to})` }} aria-hidden="true">
      <span>{item.name.charAt(0).toUpperCase()}</span>
    </div>
  );
}
