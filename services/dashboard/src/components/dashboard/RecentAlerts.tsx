import { Link } from "react-router-dom";
import type { Alert } from "../../types/alert";
import { SeverityBadge } from "../alerts/SeverityBadge";
import { formatDateTime } from "../../utils/format";

interface Props {
  alerts: Alert[];
}

export function RecentAlerts({ alerts }: Props) {
  return (
    <div className="rounded border border-gray-200 bg-white p-4">
      <h2 className="mb-3 text-sm font-medium text-gray-700">Recent alerts</h2>
      {alerts.length === 0 && <p className="text-sm text-gray-400">No alerts yet.</p>}
      <ul className="divide-y divide-gray-100">
        {alerts.map((alert) => (
          <li key={alert.id} className="flex items-center justify-between py-2 text-sm">
            <Link to={`/alerts/${alert.id}`} className="text-gray-800 hover:text-accent">
              {alert.title}
            </Link>
            <div className="flex items-center gap-3 text-gray-500">
              <SeverityBadge severity={alert.severity} />
              <span>{formatDateTime(alert.receivedAt)}</span>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
