import type { AlertFilters as Filters } from "../../types/alert";

interface Props {
  filters: Filters;
  onChange: (filters: Filters) => void;
}

const severities = ["INFO", "MINOR", "MAJOR", "CRITICAL"];
const statuses = [
  "RECEIVED", "VALIDATED", "ENRICHED", "CLASSIFIED", "ASSIGNED",
  "NOTIFIED", "ACKNOWLEDGED", "IN_PROGRESS", "ESCALATED", "RESOLVED", "CLOSED"
];

export function AlertFiltersBar({ filters, onChange }: Props) {
  return (
    <div className="flex flex-wrap items-center gap-2 rounded border border-gray-200 bg-white p-3">
      <input
        type="text"
        placeholder="Search alerts..."
        value={filters.search ?? ""}
        onChange={(e) => onChange({ ...filters, search: e.target.value, page: 0 })}
        className="w-56 rounded border border-gray-300 px-2 py-1 text-sm focus:border-accent focus:outline-none"
      />

      <select
        value={filters.severity ?? ""}
        onChange={(e) => onChange({ ...filters, severity: e.target.value || undefined, page: 0 })}
        className="rounded border border-gray-300 px-2 py-1 text-sm focus:border-accent focus:outline-none"
      >
        <option value="">All severities</option>
        {severities.map((s) => (
          <option key={s} value={s}>{s}</option>
        ))}
      </select>

      <select
        value={filters.status ?? ""}
        onChange={(e) => onChange({ ...filters, status: e.target.value || undefined, page: 0 })}
        className="rounded border border-gray-300 px-2 py-1 text-sm focus:border-accent focus:outline-none"
      >
        <option value="">All statuses</option>
        {statuses.map((s) => (
          <option key={s} value={s}>{s}</option>
        ))}
      </select>

      <input
        type="text"
        placeholder="Department"
        value={filters.department ?? ""}
        onChange={(e) => onChange({ ...filters, department: e.target.value || undefined, page: 0 })}
        className="w-32 rounded border border-gray-300 px-2 py-1 text-sm focus:border-accent focus:outline-none"
      />

      <label className="flex items-center gap-1 text-sm text-gray-600">
        <input
          type="checkbox"
          checked={filters.unassigned ?? false}
          onChange={(e) => onChange({ ...filters, unassigned: e.target.checked || undefined, page: 0 })}
        />
        Unassigned only
      </label>
    </div>
  );
}
