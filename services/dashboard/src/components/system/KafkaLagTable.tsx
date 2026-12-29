import type { KafkaLag } from "../../types/service";

interface Props {
  lagReport: KafkaLag[];
}

export function KafkaLagTable({ lagReport }: Props) {
  return (
    <div className="rounded border border-gray-200 bg-white p-4">
      <h2 className="mb-3 text-sm font-medium text-gray-700">Kafka consumer lag</h2>
      <table className="w-full text-left text-sm">
        <thead className="text-xs uppercase text-gray-500">
          <tr>
            <th className="py-1">Consumer group</th>
            <th className="py-1">Topic</th>
            <th className="py-1 text-right">Lag</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-100">
          {lagReport.map((row) => (
            <tr key={`${row.consumerGroup}-${row.topic}`}>
              <td className="py-1.5 text-gray-800">{row.consumerGroup}</td>
              <td className="py-1.5 text-gray-500">{row.topic}</td>
              <td className={`py-1.5 text-right font-medium ${row.healthy ? "text-green-600" : "text-red-600"}`}>
                {row.lag < 0 ? "n/a" : row.lag}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
