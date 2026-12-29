import type { DepartmentStats } from "../../types/dashboard";

interface Props {
  data: DepartmentStats[];
}

export function DepartmentBreakdown({ data }: Props) {
  const max = Math.max(...data.map((d) => d.alertCount), 1);

  return (
    <div className="rounded border border-gray-200 bg-white p-4">
      <h2 className="mb-3 text-sm font-medium text-gray-700">Alerts by department</h2>
      {data.length === 0 && <p className="text-sm text-gray-400">No data yet.</p>}
      <div className="space-y-2">
        {data.map((row) => (
          <div key={row.departmentName} className="flex items-center gap-3 text-sm">
            <div className="w-24 shrink-0 text-gray-600">{row.departmentName}</div>
            <div className="h-2 flex-1 rounded bg-gray-100">
              <div
                className="h-2 rounded bg-accent"
                style={{ width: `${(row.alertCount / max) * 100}%` }}
              />
            </div>
            <div className="w-8 shrink-0 text-right text-gray-500">{row.alertCount}</div>
          </div>
        ))}
      </div>
    </div>
  );
}
