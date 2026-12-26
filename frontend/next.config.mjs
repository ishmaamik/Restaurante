/** @type {import('next').NextConfig} */
const nextConfig = {
  // cacheComponents is left off: it keeps visited pages mounted while hidden, so
  // forms (including passwords) would survive navigation and sign-in changes.
};

export default nextConfig;
