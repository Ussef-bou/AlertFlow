import { useEffect, useState } from "react";
import { PageContainer } from "../components/layout/PageContainer";
import { ServiceStatusList } from "../components/system/ServiceStatusList";
import { KafkaLagTable } from "../components/system/KafkaLagTable";
import { dashboardApi } from "../services/dashboardApi";
import type { ServiceStatus, KafkaLag } from "../types/service";

export function SystemPage() {
  const [services, setServices] = useState<ServiceStatus[]>([]);
  const [kafkaLag, setKafkaLag] = useState<KafkaLag[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      const [serviceData, lagData] = await Promise.all([
        dashboardApi.getServices(),
        dashboardApi.getKafkaLag()
      ]);
      if (!cancelled) {
        setServices(serviceData);
        setKafkaLag(lagData);
        setLoading(false);
      }
    }

    load();
    const interval = setInterval(load, 10000);
    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, []);

  if (loading) {
    return (
      <PageContainer>
        <p className="text-sm text-gray-400">Loading system status...</p>
      </PageContainer>
    );
  }

  return (
    <PageContainer>
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <ServiceStatusList services={services} />
        <KafkaLagTable lagReport={kafkaLag} />
      </div>
    </PageContainer>
  );
}
