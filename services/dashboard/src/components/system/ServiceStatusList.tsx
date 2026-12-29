import type { ServiceStatus } from "../../types/service";

interface Props {
  services: ServiceStatus[];
}

export function ServiceStatusList({ services }: Props) {
  return (
    <div className="rounded border border-gray-200 bg-white p-4">
      <h2 className="mb-3 text-sm font-medium text-gray-700">Service health</h2>
      <ul className="divide-y divide-gray-100 text-sm">
        {services.map((service) => (
          <li key={service.serviceName} className="flex items-center justify-between py-2">
            <span className="text-gray-800">{service.serviceName}</span>
            <div className="flex items-center gap-2">
              {service.responseTimeMs !== null && (
                <span className="text-xs text-gray-400">{service.responseTimeMs}ms</span>
              )}
              <span
                className={`h-2 w-2 rounded-full ${
                  service.status === "UP" ? "bg-green-500" : "bg-red-500"
                }`}
                title={service.errorMessage ?? service.status}
              />
              <span className="text-xs text-gray-500">{service.status}</span>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
