import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { PageContainer } from "../components/layout/PageContainer";
import { SeverityBadge } from "../components/alerts/SeverityBadge";
import { AlertTimeline } from "../components/alerts/AlertTimeline";
import { useAlertDetails } from "../hooks/useAlertDetails";
import { formatDateTime, formatDuration } from "../utils/format";

export function AlertDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const { alert, loading, error } = useAlertDetails(id);
  const [remaining, setRemaining] = useState<number | null>(null);

  useEffect(() => {
    if (!alert || alert.sla.status !== "ON_TRACK") {
      setRemaining(alert?.sla.remainingSeconds ?? null);
      return;
    }
    setRemaining(alert.sla.remainingSeconds);
    const interval = setInterval(() => {
      setRemaining((prev) => (prev !== null ? Math.max(prev - 1, 0) : null));
    }, 1000);
    return () => clearInterval(interval);
  }, [alert]);

  if (loading) {
    return (
      <PageContainer>
        <p className="text-sm text-gray-400">Loading alert...</p>
      </PageContainer>
    );
  }

  if (error || !alert) {
    return (
      <PageContainer>
        <p className="text-sm text-red-600">Could not load this alert: {error}</p>
      </PageContainer>
    );
  }

  return (
    <PageContainer>
      <Link to="/alerts" className="text-xs text-gray-500 hover:text-accent">← Back to alerts</Link>

      <div className="mt-2 flex items-center justify-between">
        <h2 className="text-lg font-semibold text-gray-900">{alert.title}</h2>
        <SeverityBadge severity={alert.classification?.severity ?? null} />
      </div>
      <p className="mt-1 text-sm text-gray-500">
        {alert.departmentName} · {alert.sourceName} · received {formatDateTime(alert.receivedAt)}
      </p>
      {alert.description && <p className="mt-3 text-sm text-gray-700">{alert.description}</p>}

      <div className="mt-6 grid grid-cols-1 gap-4 lg:grid-cols-3">
        <section className="rounded border border-gray-200 bg-white p-4">
          <h3 className="mb-2 text-sm font-medium text-gray-700">Classification</h3>
          {alert.classification ? (
            <dl className="space-y-1 text-sm">
              <Row label="Severity" value={alert.classification.severity} />
              <Row label="Confidence" value={`${(alert.classification.confidence * 100).toFixed(1)}%`} />
              <Row label="Model" value={alert.classification.modelVersion} />
              <Row label="Fallback used" value={alert.classification.usedFallback ? "Yes" : "No"} />
            </dl>
          ) : (
            <p className="text-sm text-gray-400">Not classified yet.</p>
          )}
          {alert.classification && Object.keys(alert.classification.topFeatures).length > 0 && (
            <div className="mt-3 border-t border-gray-100 pt-3">
              <h4 className="mb-1 text-xs font-medium uppercase text-gray-400">Top features</h4>
              <dl className="space-y-1 text-sm">
                {Object.entries(alert.classification.topFeatures).map(([key, value]) => (
                  <Row key={key} label={key} value={String(value)} />
                ))}
              </dl>
            </div>
          )}
        </section>

        <section className="rounded border border-gray-200 bg-white p-4">
          <h3 className="mb-2 text-sm font-medium text-gray-700">Decision</h3>
          <dl className="space-y-1 text-sm">
            <Row label="Tier" value={alert.decision.tier ?? "—"} />
            <Row label="Criticality" value={alert.decision.criticalityLevelApplied ?? "—"} />
            <Row label="Correlated" value={alert.decision.correlatedApplied ? "Yes" : "No"} />
            <Row label="Assigned to" value={alert.decision.assignedToName ?? "Unassigned"} />
            <Row label="Escalation level" value={String(alert.decision.escalationLevel)} />
            <Row label="Status" value={alert.status} />
          </dl>
        </section>

        <section className="rounded border border-gray-200 bg-white p-4">
          <h3 className="mb-2 text-sm font-medium text-gray-700">SLA</h3>
          {alert.sla.durationSeconds ? (
            <>
              <div className={`text-2xl font-semibold ${alert.sla.status === "BREACHED" ? "text-red-600" : "text-gray-900"}`}>
                {formatDuration(remaining ?? 0)}
              </div>
              <p className="mt-1 text-xs text-gray-500">
                Started {formatDateTime(alert.sla.startedAt)} · status {alert.sla.status}
              </p>
            </>
          ) : (
            <p className="text-sm text-gray-400">No SLA started yet.</p>
          )}
        </section>
      </div>

      <div className="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2">
        <section className="rounded border border-gray-200 bg-white p-4">
          <h3 className="mb-2 text-sm font-medium text-gray-700">Assignment attempts</h3>
          {alert.assignments.length === 0 ? (
            <p className="text-sm text-gray-400">No assignment attempt yet.</p>
          ) : (
            <ul className="divide-y divide-gray-100 text-sm">
              {alert.assignments.map((assignment, index) => (
                <li key={index} className="py-2">
                  <div className="flex justify-between">
                    <span className="text-gray-800">{assignment.assignedToName ?? "No recipient available"}</span>
                    <span className="text-gray-500">{assignment.outcome}</span>
                  </div>
                  <div className="text-xs text-gray-400">
                    Level {assignment.escalationLevel} · {formatDateTime(assignment.assignedAt)}
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="rounded border border-gray-200 bg-white p-4">
          <h3 className="mb-2 text-sm font-medium text-gray-700">Notifications</h3>
          {alert.notifications.length === 0 ? (
            <p className="text-sm text-gray-400">No notification sent yet.</p>
          ) : (
            <ul className="divide-y divide-gray-100 text-sm">
              {alert.notifications.map((notification, index) => (
                <li key={index} className="py-2">
                  <div className="flex justify-between">
                    <span className="text-gray-800">{notification.recipientName ?? "—"}</span>
                    <span className="text-gray-500">{notification.status}</span>
                  </div>
                  <div className="text-xs text-gray-400">
                    {notification.channel} · {formatDateTime(notification.sentAt ?? notification.createdAt)}
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>

      <section className="mt-4 rounded border border-gray-200 bg-white p-4">
        <h3 className="mb-3 text-sm font-medium text-gray-700">Timeline</h3>
        <AlertTimeline events={alert.timeline} />
      </section>
    </PageContainer>
  );
}

function Row({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex justify-between">
      <dt className="text-gray-500">{label}</dt>
      <dd className="text-gray-800">{value}</dd>
    </div>
  );
}
