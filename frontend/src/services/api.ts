
import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080",
  headers: { "Content-Type": "application/json" },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("linuxlab_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export interface AuthResponse {
  token: string;
  username: string;
  role: string;
}

export interface SystemInfo {
  operatingSystem: string;
  osVersion: string;
  architecture: string;
  javaVersion: string;
  availableProcessors: number;
}

export interface MemoryInfo {
  totalMemory: number;
  freeMemory: number;
  usedMemory: number;
}

export interface DiskInfo {
  path: string;
  totalSpace: number;
  freeSpace: number;
  usableSpace: number;
}

export interface ProcessInfo {
  pid: number;
  name: string;
  state: string;
  user: string;
  command: string;
  cpuUsage: number;
  memoryUsage: number;
}

export interface CpuUsage {
  cpuUsage: number;
}

export interface CpuLoad {
  systemLoadAverage: number;
  availableProcessors: number;
}

export interface ProcessSummary {
  totalProcesses: number;
  runningProcesses: number;
  sleepingProcesses: number;
  stoppedProcesses: number;
  zombieProcesses: number;
  otherProcesses: number;
}

// Ubuntu monitoring response
export interface UbuntuMetrics {
  hostname: string;
  operating_system: string;
  architecture: string;
  cpu_usage_percent: number;
  uptime_seconds: number;
  memory: {
    total_kb: number;
    used_kb: number;
    available_kb: number;
    usage_percent: number;
  };
  disk: {
    total_bytes: number;
    used_bytes: number;
    available_bytes: number;
    usage_percent: number;
  };
  network: Record<string, {
    bytes_received: number;
    bytes_transmitted: number;
    packets_received: number;
    packets_transmitted: number;
  }>;
  processes: Array<{
    pid: number;
    name: string;
    cpu_percent: number;
    memory_percent: number;
  }>;
}

export const authApi = {
  login: (username: string, password: string) =>
      api.post<AuthResponse>("/api/auth/login", { username, password }),

  register: (username: string, email: string, password: string) =>
      api.post<AuthResponse>("/api/auth/register", {
        username, email, password,
      }),
};

export const systemApi = {
  info: () => api.get<SystemInfo>("/api/system/info"),
  full: () => api.get("/api/system/full"),
  memory: () => api.get<MemoryInfo>("/api/system/memory"),
  disk: () => api.get<DiskInfo>("/api/system/disk"),
  cpu: () => api.get<CpuUsage>("/api/system/cpu-usage"),
  cpuLoad: () => api.get<CpuLoad>("/api/system/cpu-load"),
  processes: () => api.get<ProcessInfo[]>("/api/processes"),
  processSummary: () => api.get<ProcessSummary>("/api/system/process-summary"),
  uptime: () => api.get<string>("/api/system/uptime"),
  adminDashboard: () => api.get("/api/admin/dashboard"),
};

export const ubuntuApi = {
  metrics: () => api.get<UbuntuMetrics>("/api/ubuntu/metrics"),
};

export default api;
