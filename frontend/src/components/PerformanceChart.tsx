import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";

interface PerformancePoint {
  time: string;
  cpu: number;
  memory: number;
}

interface PerformanceChartProps {
  history: PerformancePoint[];
}

export default function PerformanceChart({
  history,
}: PerformanceChartProps) {
  return (
    <div className="chart-area">
      <ResponsiveContainer width="100%" height="100%">
        <AreaChart data={history}>
          <defs>
            <linearGradient id="cpuGradient" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#8b7cff" stopOpacity={0.3} />
              <stop offset="95%" stopColor="#8b7cff" stopOpacity={0} />
            </linearGradient>
            <linearGradient id="memoryGradient" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#35c6a3" stopOpacity={0.25} />
              <stop offset="95%" stopColor="#35c6a3" stopOpacity={0} />
            </linearGradient>
          </defs>

          <CartesianGrid strokeDasharray="3 3" stroke="#263044" />
          <XAxis dataKey="time" tick={{ fill: "#8792a8", fontSize: 11 }} />
          <YAxis domain={[0, 100]} tick={{ fill: "#8792a8", fontSize: 11 }} />
          <Tooltip
            contentStyle={{
              background: "#151e2e",
              border: "1px solid #2a3549",
              borderRadius: 10,
            }}
          />
          <Area
            type="monotone"
            dataKey="cpu"
            name="CPU %"
            stroke="#9b8cff"
            fill="url(#cpuGradient)"
            strokeWidth={2}
          />
          <Area
            type="monotone"
            dataKey="memory"
            name="Memory %"
            stroke="#35c6a3"
            fill="url(#memoryGradient)"
            strokeWidth={2}
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}
