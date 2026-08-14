import type { NextConfig } from "next";

const EXPENSE_API = process.env.EXPENSE_API_URL || "http://localhost:8081";
const SETTLEMENT_API = process.env.SETTLEMENT_API_URL || "http://localhost:8082";
const OPTIMIZATION_API = process.env.OPTIMIZATION_API_URL || "http://localhost:8083";
const NOTIFICATION_API = process.env.NOTIFICATION_API_URL || "http://localhost:8084";

const nextConfig: NextConfig = {
  output: "standalone",
  rewrites() {
    return [
      { source: "/api/groups/:path*", destination: `${EXPENSE_API}/api/groups/:path*` },
      { source: "/api/settlements/:path*", destination: `${SETTLEMENT_API}/api/settlements/:path*` },
      { source: "/api/optimize/:path*", destination: `${OPTIMIZATION_API}/api/optimize/:path*` },
      { source: "/api/notifications/:path*", destination: `${NOTIFICATION_API}/api/notifications/:path*` },
    ];
  },
};

export default nextConfig;
