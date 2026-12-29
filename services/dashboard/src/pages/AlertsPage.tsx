import { useState } from "react";
import { PageContainer } from "../components/layout/PageContainer";
import { AlertFiltersBar } from "../components/alerts/AlertFiltersBar";
import { AlertTable } from "../components/alerts/AlertTable";
import { Pagination } from "../components/alerts/Pagination";
import { useAlerts } from "../hooks/useAlerts";
import type { AlertFilters } from "../types/alert";

export function AlertsPage() {
  const [filters, setFilters] = useState<AlertFilters>({ page: 0, size: 25 });
  const { data, loading, error } = useAlerts(filters);

  return (
    <PageContainer>
      <div className="mb-3">
        <AlertFiltersBar filters={filters} onChange={setFilters} />
      </div>

      {loading && !data && <p className="text-sm text-gray-400">Loading alerts...</p>}
      {error && <p className="text-sm text-red-600">Could not load alerts: {error}</p>}

      {data && (
        <>
          <AlertTable alerts={data.content} />
          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            onChange={(page) => setFilters({ ...filters, page })}
          />
        </>
      )}
    </PageContainer>
  );
}
