interface KpiCardProps {
  label: string;
  value: number;
  tone?: "default" | "critical" | "warning";
}

const toneClasses: Record<string, string> = {
  default: "text-gray-900",
  critical: "text-red-600",
  warning: "text-orange-600"
};

export function KpiCard({ label, value, tone = "default" }: KpiCardProps) {
  return (
    <div className="rounded border border-gray-200 bg-white px-4 py-3">
      <div className="text-xs text-gray-500">{label}</div>
      <div className={`mt-1 text-2xl font-semibold ${toneClasses[tone]}`}>{value}</div>
    </div>
  );
}
