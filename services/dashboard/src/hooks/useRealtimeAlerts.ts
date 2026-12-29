import { useEffect, useState } from "react";
import { websocketService } from "../services/websocketService";
import type { AlertDetails } from "../types/alert";

/**
 * Keeps the most recent real-time alert pushed over the WebSocket, so pages can
 * show a small "new alert" banner and re-fetch their own data when it changes.
 */
export function useRealtimeAlerts() {
  const [lastAlert, setLastAlert] = useState<AlertDetails | null>(null);

  useEffect(() => {
    const unsubscribe = websocketService.subscribe((alert) => setLastAlert(alert));
    return unsubscribe;
  }, []);

  return lastAlert;
}
