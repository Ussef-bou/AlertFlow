import { useEffect, useState } from "react";
import { alertsApi } from "../services/alertsApi";
import type { AlertDetails } from "../types/alert";

export function useAlertDetails(id: string | undefined) {
  const [alert, setAlert] = useState<AlertDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let cancelled = false;

    async function load() {
      try {
        setLoading(true);
        const result = await alertsApi.getById(id!);
        if (!cancelled) {
          setAlert(result);
          setError(null);
        }
      } catch (e) {
        if (!cancelled) setError(e instanceof Error ? e.message : "Failed to load alert");
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, [id]);

  return { alert, loading, error };
}
