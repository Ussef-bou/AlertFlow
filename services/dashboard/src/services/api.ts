// Base URL for the dashboard-bff. Set VITE_API_BASE_URL in a .env file to override
// (defaults to the BFF's default port from its own application.yml).
const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8088";

async function request<T>(path: string): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`);
  if (!response.ok) {
    const body = await response.text().catch(() => "");
    throw new Error(`Request to ${path} failed with ${response.status}: ${body}`);
  }
  return response.json() as Promise<T>;
}

export const api = { request, BASE_URL };
