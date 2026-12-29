import type { TimelineEvent } from "../../types/alert";
import { formatDateTime } from "../../utils/format";

interface Props {
  events: TimelineEvent[];
}

export function AlertTimeline({ events }: Props) {
  if (events.length === 0) {
    return <p className="text-sm text-gray-400">No timeline data yet.</p>;
  }

  return (
    <ol className="space-y-4">
      {events.map((event, index) => (
        <li key={index} className="flex gap-3">
          <div className="flex flex-col items-center">
            <span className="mt-1 h-2 w-2 rounded-full bg-accent" />
            {index < events.length - 1 && <span className="mt-1 h-full w-px bg-gray-200" />}
          </div>
          <div className="pb-4">
            <div className="text-sm font-medium text-gray-800">{event.label}</div>
            <div className="text-xs text-gray-500">{formatDateTime(event.occurredAt)}</div>
            {event.detail && <div className="mt-1 text-xs text-gray-500">{event.detail}</div>}
          </div>
        </li>
      ))}
    </ol>
  );
}
