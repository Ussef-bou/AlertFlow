interface Props {
  status: string;
}

const labels: Record<string, string> = {
  RECEIVED: "Received",
  VALIDATED: "Validated",
  ENRICHED: "Enriched",
  CLASSIFIED: "Classified",
  ASSIGNED: "Assigned",
  NOTIFIED: "Notified",
  ACKNOWLEDGED: "Acknowledged",
  IN_PROGRESS: "In progress",
  ESCALATED: "Escalated",
  RESOLVED: "Resolved",
  CLOSED: "Closed",
  REJECTED: "Rejected",
  DUPLICATE_MERGED: "Duplicate"
};

export function StatusBadge({ status }: Props) {
  return <span className="text-xs text-gray-600">{labels[status] ?? status}</span>;
}
