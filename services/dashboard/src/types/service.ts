export interface ServiceStatus {
  serviceName: string;
  status: string;
  responseTimeMs: number | null;
  errorMessage: string | null;
}

export interface KafkaLag {
  consumerGroup: string;
  topic: string;
  lag: number;
  healthy: boolean;
  errorMessage: string | null;
}
