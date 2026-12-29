interface Props {
  severity: string | null;
}

const styles: Record<string, string> = {
  CRITICAL: "bg-red-50 text-red-700",
  MAJOR: "bg-orange-50 text-orange-700",
  MINOR: "bg-yellow-50 text-yellow-700",
  INFO: "bg-gray-100 text-gray-600"
};

export function SeverityBadge({ severity }: Props) {
  if (!severity) {
    return <span className="text-xs text-gray-400">—</span>;
  }
  return (
    <span className={`rounded px-2 py-0.5 text-xs font-medium ${styles[severity] ?? styles.INFO}`}>
      {severity}
    </span>
  );
}
