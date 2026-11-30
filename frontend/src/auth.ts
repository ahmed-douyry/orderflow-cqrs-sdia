import Keycloak from "keycloak-js";
export const auth = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || "http://localhost:8180",
  realm: "orderflow",
  clientId: "orderflow-web",
});
let initialized: Promise<boolean> | undefined;
export function initializeAuth() {
  return (initialized ??= auth.init({
    onLoad: "check-sso",
    pkceMethod: "S256",
    checkLoginIframe: false,
  }));
}
export async function api<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  await auth.updateToken(30);
  const response = await fetch(
    `${import.meta.env.VITE_API_URL || ""}/api/${path}`,
    {
      ...options,
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${auth.token}`,
        ...options.headers,
      },
    },
  );
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Error(
      problem.detail || `Requête impossible (${response.status})`,
    );
  }
  return response.json();
}
