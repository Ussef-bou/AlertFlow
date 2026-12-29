import { Link } from "react-router-dom";
import type { Alert } from "../../types/alert";
import { SeverityBadge } from "./SeverityBadge";
import { StatusBadge } from "./StatusBadge";
import { formatDateTime } from "../../utils/format";

interface Props {
  alerts: Alert[];
}

export function AlertTable({ alerts }: Props) {
  if (alerts.length === 0) {
    return (
      <div className="rounded border border-gray-200 bg-white p-6 text-center text-sm text-gray-400">
        No alerts match the current filters.
      </div>
    );
  }

  return (
    <div className="overflow-x-auto rounded border border-gray-200 bg-white">
      <table className="w-full text-left text-sm">
        <thead className="border-b border-gray-200 bg-gray-50 text-xs uppercase text-gray-500">
          <tr>
            <th className="px-3 py-2">Title</th>
            <th className="px-3 py-2">Department</th>
            <th className="px-3 py-2">Severity</th>
            <th className="px-3 py-2">Status</th>
            <th className="px-3 py-2">Assigned to</th>
            <th className="px-3 py-2">Received</th>
            <th className="px-3 py-2">SLA</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-100">
          {alerts.map((alert) => (
            <tr key={alert.id} className="hover:bg-gray-50">
              <td className="px-3 py-2">
                <Link to={`/alerts/${alert.id}`} className="text-gray-800 hover:text-accent">
                  {alert.title}
                </Link>
              </td>
              <td className="px-3 py-2 text-gray-600">{alert.departmentName ?? "—"}</td>
              <td className="px-3 py-2"><SeverityBadge severity={alert.severity} /></td>
              <td className="px-3 py-2"><StatusBadge status={alert.status} /></td>
              <td className="px-3 py-2 text-gray-600">
                {alert.assignedToName ?? (alert.unassigned ? "Unassigned" : "—")}
              </td>
              <td className="px-3 py-2 text-gray-500">{formatDateTime(alert.receivedAt)}</td>
              <td className="px-3 py-2">
                {alert.slaBreached === true && <span className="text-red-600">Breached</span>}
                {alert.slaBreached === false && <span className="text-gray-500">On track</span>}
                {alert.slaBreached === null && <span className="text-gray-300">—</span>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
