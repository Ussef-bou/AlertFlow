export function formatDateTime(value: string | null): string {
  if (!value) return "—";
  const date = new Date(value);
  return date.toLocaleString(undefined, {
    dateStyle: "short",
    timeStyle: "medium"
  });
}

export function formatDuration(totalSeconds: number): string {
  const minutes = Math.floor(Math.abs(totalSeconds) / 60);
  const seconds = Math.abs(totalSeconds) % 60;
  const sign = totalSeconds < 0 ? "-" : "";
  return `${sign}${String(minutes).padStart(2, "0")}:${String(seconds).padStart(2, "0")}`;
}
