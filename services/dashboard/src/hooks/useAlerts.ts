import { useCallback, useEffect, useState } from "react";
import { alertsApi } from "../services/alertsApi";
import type { Alert, AlertFilters, Page } from "../types/alert";

export function useAlerts(filters: AlertFilters) {
  const [data, setData] = useState<Page<Alert> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      setLoading(true);
      const result = await alertsApi.list(filters);
      setData(result);
      setError(null);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to load alerts");
    } finally {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [JSON.stringify(filters)]);

  useEffect(() => {
    load();
  }, [load]);

  return { data, loading, error, reload: load };
}
