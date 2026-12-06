
import axios from "axios";

import {
  lazy,
  Suspense,
  useCallback,
  useEffect,
  useState,
} from "react";

import type { FormEvent, ReactNode } from "react";

import {
  Activity,
  Cpu,
  HardDrive,
  MemoryStick,
  Monitor,
  RefreshCw,
  LogOut,
  Search,
  ShieldCheck,
  Terminal,
  Users,
  Zap,
} from "lucide-react";

import {
  authApi,
  systemApi,
  ubuntuApi,
  type SystemInfo,
  type MemoryInfo,
  type DiskInfo,
  type ProcessInfo,
  type CpuUsage,
  type CpuLoad,
  type ProcessSummary,
} from "./services/api";

import "./App.css";

// Load the performance chart only when required.
const PerformanceChart = lazy(
    () => import("./components/PerformanceChart")
);

interface User {
  username: string;
  role: string;
}

function App() {
  const [user, setUser] = useState<User | null>(() => {
    const username = localStorage.getItem("linuxlab_username");
    const role = localStorage.getItem("linuxlab_role");

    return username && role ? { username, role } : null;
  });

  const [mode, setMode] = useState<"login" | "register">("login");
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const [system, setSystem] = useState<SystemInfo | null>(null);
  const [memory, setMemory] = useState<MemoryInfo | null>(null);
  const [disk, setDisk] = useState<DiskInfo | null>(null);
  const [cpu, setCpu] = useState<CpuUsage | null>(null);
  const [cpuLoad, setCpuLoad] = useState<CpuLoad | null>(null);
  const [summary, setSummary] = useState<ProcessSummary | null>(null);
  const [processes, setProcesses] = useState<ProcessInfo[]>([]);
  const [uptime, setUptime] = useState("");
  const [search, setSearch] = useState("");

  const [history, setHistory] = useState<
      { time: string; cpu: number; memory: number }[]
  >([]);

  const [lastUpdated, setLastUpdated] = useState("");
  const [activePage, setActivePage] = useState("Overview");
  const [adminMessage, setAdminMessage] = useState("");

  // Load Ubuntu monitoring information.
  const loadDashboard = useCallback(async () => {
    try {
      const response = await ubuntuApi.metrics();
      const m = response.data;

      const cpuValue = Number(m.cpu_usage_percent ?? 0);
      const memoryTotal = Number(m.memory.total_kb ?? 0) * 1024;
      const memoryUsed = Number(m.memory.used_kb ?? 0) * 1024;
      const diskTotal = Number(m.disk.total_bytes ?? 0);
      const diskAvailable = Number(m.disk.available_bytes ?? 0);

      setSystem({
        operatingSystem: m.operating_system || "Ubuntu Linux",
        osVersion: m.hostname || "Ubuntu VM",
        architecture: m.architecture,
        javaVersion: "Not applicable",
        availableProcessors: 0,
      });

      setCpu({ cpuUsage: cpuValue });

      setMemory({
        totalMemory: memoryTotal,
        freeMemory: Math.max(0, memoryTotal - memoryUsed),
        usedMemory: memoryUsed,
      });

      setDisk({
        path: "/",
        totalSpace: diskTotal,
        freeSpace: diskAvailable,
        usableSpace: diskAvailable,
      });

      const processList: ProcessInfo[] = (m.processes || []).map((p) => ({
        pid: p.pid,
        name: p.name,
        state: "—",
        user: "—",
        command: p.name,
        cpuUsage: Number(p.cpu_percent ?? 0),
        memoryUsage: Number(p.memory_percent ?? 0),
      }));

      setProcesses(processList);
      setCpuLoad(null);

      setSummary({
        totalProcesses: processList.length,
        runningProcesses: 0,
        sleepingProcesses: 0,
        stoppedProcesses: 0,
        zombieProcesses: 0,
        otherProcesses: 0,
      });

      const seconds = Number(m.uptime_seconds ?? 0);
      const hours = Math.floor(seconds / 3600);
      const minutes = Math.floor((seconds % 3600) / 60);

      setUptime(`${hours}h ${minutes}m`);

      setHistory((old) => [
        ...old.slice(-19),
        {
          time: new Date().toLocaleTimeString(),
          cpu: cpuValue,
          memory:
              memoryTotal > 0
                  ? (memoryUsed / memoryTotal) * 100
                  : 0,
        },
      ]);

      setLastUpdated(new Date().toLocaleTimeString());
      setError("");
    } catch {
      setError(
          "Unable to load Ubuntu metrics. Check the backend and Ubuntu agent."
      );
    }
  }, []);

  // Refresh monitoring information every 10 seconds.
  // Refresh monitoring information every 10 seconds.
  // Refresh monitoring information every 10 seconds.
  useEffect(() => {
    if (!user) return;

    let cancelled = false;

    const refreshDashboard = () => {
      if (!cancelled) {
        void loadDashboard();
      }
    };

    // Load dashboard after the effect completes.
    const initialTimer = window.setTimeout(refreshDashboard, 0);

    // Continue refreshing every 10 seconds.
    const intervalTimer = window.setInterval(
        refreshDashboard,
        10000
    );

    return () => {
      cancelled = true;
      window.clearTimeout(initialTimer);
      window.clearInterval(intervalTimer);
    };
  }, [user, loadDashboard]);

  // Login and registration.
  const handleAuth = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response =
          mode === "login"
              ? await authApi.login(username, password)
              : await authApi.register(username, email, password);

      const data = response.data;

      localStorage.setItem("linuxlab_token", data.token);
      localStorage.setItem("linuxlab_username", data.username);
      localStorage.setItem("linuxlab_role", data.role);

      setUser({
        username: data.username,
        role: data.role,
      });

      setPassword("");
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        setError(
            err.response?.data?.message ||
            err.response?.data ||
            "Authentication failed. Check your details and try again."
        );
      } else {
        setError("An unexpected error occurred. Please try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  // Sign out.
  const logout = () => {
    localStorage.removeItem("linuxlab_token");
    localStorage.removeItem("linuxlab_username");
    localStorage.removeItem("linuxlab_role");

    setUser(null);
    setSystem(null);
    setProcesses([]);
    setHistory([]);
    setActivePage("Overview");
  };

  // Admin dashboard.
  const openAdmin = async () => {
    try {
      const response = await systemApi.adminDashboard();

      setAdminMessage(
          typeof response.data === "string"
              ? response.data
              : JSON.stringify(response.data)
      );

      setActivePage("Admin");
    } catch {
      setError(
          "Admin access denied or the server could not be reached."
      );
    }
  };

  // Convert bytes into readable units.
  const formatBytes = (bytes: number) => {
    if (!Number.isFinite(bytes)) return "—";
    if (bytes === 0) return "0 B";

    const units = ["B", "KB", "MB", "GB", "TB"];
    const index = Math.floor(Math.log(bytes) / Math.log(1024));

    return `${(bytes / Math.pow(1024, index)).toFixed(1)} ${units[index]}`;
  };

  const percentage = (used: number, total: number) =>
      total > 0
          ? Math.min(100, Math.max(0, (used / total) * 100))
          : 0;

  const filteredProcesses = processes.filter((process) =>
      `${process.name} ${process.pid} ${process.user} ${process.command}`
          .toLowerCase()
          .includes(search.toLowerCase())
  );

  // Login and registration screen.
  if (!user) {
    return (
        <div className="auth-screen">
          <div className="auth-decoration">
            <div className="auth-brand">
              <Terminal size={25} /> LinuxPracticeLab
            </div>

            <div className="auth-copy">
            <span className="eyebrow">
              SYSTEM MONITORING PLATFORM
            </span>

              <h1>
                Understand your system.
                <br />
                <span>Take control.</span>
              </h1>

              <p>
                A unified dashboard for system health, resource
                utilization, and process monitoring.
              </p>

              <div className="auth-feature">
                <Activity /> Real-time system monitoring
              </div>

              <div className="auth-feature">
                <ShieldCheck /> Secure JWT authentication
              </div>

              <div className="auth-feature">
                <Zap /> Live performance insights
              </div>
            </div>

            <div className="auth-footer">
              LINUX PRACTICE LAB · SYSTEM INTELLIGENCE
            </div>
          </div>

          <div className="auth-panel">
            <form className="auth-form" onSubmit={handleAuth}>
              <div className="mobile-brand">
                <Terminal /> LinuxPracticeLab
              </div>

              <span className="eyebrow">WELCOME</span>

              <h2>
                {mode === "login"
                    ? "Sign in to your account"
                    : "Create your account"}
              </h2>

              <p className="muted">
                Access your system monitoring workspace.
              </p>

              <label>Username</label>

              <input
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                  placeholder="Enter username"
              />

              {mode === "register" && (
                  <>
                    <label>Email address</label>

                    <input
                        type="email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        required
                        placeholder="you@example.com"
                    />
                  </>
              )}

              <label>Password</label>

              <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  placeholder="Enter password"
              />

              {error && (
                  <div className="error-message">
                    {String(error)}
                  </div>
              )}

              <button className="primary-button" disabled={loading}>
                {loading
                    ? "Please wait..."
                    : mode === "login"
                        ? "Sign in"
                        : "Create account"}
              </button>

              <p className="auth-switch">
                {mode === "login"
                    ? "Don't have an account?"
                    : "Already have an account?"}

                <button
                    type="button"
                    onClick={() => {
                      setMode(mode === "login" ? "register" : "login");
                      setError("");
                    }}
                >
                  {mode === "login"
                      ? "Create account"
                      : "Sign in"}
                </button>
              </p>
            </form>
          </div>
        </div>
    );
  }

  // Main application dashboard.
  return (
      <div className="app-shell">
        <aside className="sidebar">
          <div className="brand">
            <Terminal size={24} />
            <span>LinuxPracticeLab</span>
          </div>

          <div className="nav-label">WORKSPACE</div>

          <button
              className={`nav-item ${
                  activePage === "Overview" ? "active" : ""
              }`}
              onClick={() => setActivePage("Overview")}
          >
            <Monitor /> Overview
          </button>

          <button
              className={`nav-item ${
                  activePage === "Processes" ? "active" : ""
              }`}
              onClick={() => setActivePage("Processes")}
          >
            <Activity /> Processes
          </button>

          {user.role === "ADMIN" && (
              <button
                  className={`nav-item ${
                      activePage === "Admin" ? "active" : ""
                  }`}
                  onClick={openAdmin}
              >
                <ShieldCheck /> Admin dashboard
              </button>
          )}

          <div className="sidebar-bottom">
            <div className="user-card">
              <div className="avatar">
                {user.username.charAt(0).toUpperCase()}
              </div>

              <div className="user-info">
                <strong>{user.username}</strong>
                <span>{user.role}</span>
              </div>
            </div>

            <button
                className="nav-item logout-button"
                onClick={logout}
            >
              <LogOut /> Sign out
            </button>
          </div>
        </aside>

        <main className="main-content">
          <header className="topbar">
            <div>
              <div className="breadcrumb">
                WORKSPACE / {activePage.toUpperCase()}
              </div>

              <h1>{activePage}</h1>
            </div>

            <div className="topbar-right">
            <span className="live-indicator">
              <span /> Live monitoring
            </span>

              <button
                  className="refresh-button"
                  onClick={loadDashboard}
              >
                <RefreshCw size={16} /> Refresh
              </button>
            </div>
          </header>

          {error && (
              <div className="error-message page-error">
                {String(error)}

                <button onClick={() => setError("")}>
                  Dismiss
                </button>
              </div>
          )}

          {activePage === "Overview" && (
              <>
                <section className="welcome-row">
                  <div>
                    <h2>System overview</h2>
                    <p className="muted">
                      Monitor your machine's performance and health.
                    </p>
                  </div>

                  <span className="updated-label">
                Updated {lastUpdated || "—"}
              </span>
                </section>

                <section className="stats-grid">
                  <StatCard
                      icon={<Cpu />}
                      label="CPU Usage"
                      value={`${cpu?.cpuUsage?.toFixed(1) ?? "—"}%`}
                      detail={`Load average: ${
                          cpuLoad?.systemLoadAverage?.toFixed(2) ?? "—"
                      }`}
                      progress={cpu?.cpuUsage ?? 0}
                  />

                  <StatCard
                      icon={<MemoryStick />}
                      label="Memory Used"
                      value={
                        memory ? formatBytes(memory.usedMemory) : "—"
                      }
                      detail={
                        memory
                            ? `${percentage(
                                memory.usedMemory,
                                memory.totalMemory
                            ).toFixed(1)}% of ${formatBytes(memory.totalMemory)}`
                            : "Waiting for data"
                      }
                      progress={
                        memory
                            ? percentage(memory.usedMemory, memory.totalMemory)
                            : 0
                      }
                  />

                  <StatCard
                      icon={<HardDrive />}
                      label="Disk Used"
                      value={
                        disk
                            ? formatBytes(disk.totalSpace - disk.freeSpace)
                            : "—"
                      }
                      detail={
                        disk
                            ? `${percentage(
                                disk.totalSpace - disk.freeSpace,
                                disk.totalSpace
                            ).toFixed(1)}% of ${formatBytes(disk.totalSpace)}`
                            : "Waiting for data"
                      }
                      progress={
                        disk
                            ? percentage(
                                disk.totalSpace - disk.freeSpace,
                                disk.totalSpace
                            )
                            : 0
                      }
                  />

                  <StatCard
                      icon={<Users />}
                      label="Total Processes"
                      value={summary?.totalProcesses?.toString() ?? "—"}
                      detail={`${summary?.runningProcesses ?? 0} running processes`}
                  />
                </section>

                <section className="content-grid">
                  <div className="panel chart-panel">
                    <div className="panel-heading">
                      <div>
                        <h3>Performance trends</h3>
                        <p className="muted">
                          CPU and memory utilization
                        </p>
                      </div>

                      <span className="chart-period">
                    LIVE · 10 SEC
                  </span>
                    </div>

                    <div className="chart-legend">
                      <span className="cpu-dot" /> CPU
                      <span className="memory-dot" /> Memory
                    </div>

                    <Suspense
                        fallback={
                          <div className="chart-area">
                            Loading chart...
                          </div>
                        }
                    >
                      <PerformanceChart history={history} />
                    </Suspense>
                  </div>

                  <div className="panel system-panel">
                    <div className="panel-heading">
                      <div>
                        <h3>System information</h3>
                        <p className="muted">Host environment</p>
                      </div>

                      <Monitor />
                    </div>

                    <InfoRow
                        label="Operating system"
                        value={system?.operatingSystem}
                    />

                    <InfoRow
                        label="OS version"
                        value={system?.osVersion}
                    />

                    <InfoRow
                        label="Architecture"
                        value={system?.architecture}
                    />

                    <InfoRow
                        label="Java version"
                        value={system?.javaVersion}
                    />

                    <InfoRow
                        label="Processors"
                        value={system?.availableProcessors?.toString()}
                    />

                    <InfoRow label="Uptime" value={uptime} />

                    <InfoRow
                        label="Disk available"
                        value={
                          disk ? formatBytes(disk.usableSpace) : undefined
                        }
                    />
                  </div>
                </section>

                <section className="panel process-preview">
                  <div className="panel-heading">
                    <div>
                      <h3>Top processes</h3>
                      <p className="muted">
                        Currently running processes
                      </p>
                    </div>

                    <button
                        className="text-button"
                        onClick={() => setActivePage("Processes")}
                    >
                      View all →
                    </button>
                  </div>

                  <ProcessTable
                      processes={processes.slice(0, 5)}
                  />
                </section>
              </>
          )}

          {activePage === "Processes" && (
              <section className="panel process-page">
                <div className="panel-heading">
                  <div>
                    <h3>Process monitor</h3>
                    <p className="muted">
                      {processes.length} processes detected
                    </p>
                  </div>
                </div>

                <div className="search-box">
                  <Search size={17} />

                  <input
                      value={search}
                      onChange={(e) => setSearch(e.target.value)}
                      placeholder="Search by process, PID, user, or command..."
                  />
                </div>

                <ProcessTable processes={filteredProcesses} />
              </section>
          )}

          {activePage === "Admin" && (
              <section className="panel admin-panel">
                <ShieldCheck size={32} />

                <h2>Admin access verified</h2>

                <p>
                  {adminMessage ||
                      "Your administrator endpoint responded successfully."}
                </p>
              </section>
          )}

          <footer className="footer">
            <span>LinuxPracticeLab</span>
            <span>
            System monitoring workspace · Auto-refresh every 10 seconds
          </span>
          </footer>
        </main>
      </div>
  );
}

// Dashboard statistic card.
function StatCard({
                    icon,
                    label,
                    value,
                    detail,
                    progress,
                  }: {
  icon: ReactNode;
  label: string;
  value: string;
  detail: string;
  progress?: number;
}) {
  return (
      <div className="stat-card">
        <div className="stat-top">
          <span className="stat-icon">{icon}</span>
          <span className="stat-label">{label}</span>
        </div>

        <div className="stat-value">{value}</div>
        <div className="stat-detail">{detail}</div>

        {progress !== undefined && (
            <div className="progress-track">
              <div
                  style={{
                    width: `${Math.min(100, Math.max(0, progress))}%`,
                  }}
              />
            </div>
        )}
      </div>
  );
}

// System information row.
function InfoRow({
                   label,
                   value,
                 }: {
  label: string;
  value?: string;
}) {
  return (
      <div className="info-row">
        <span>{label}</span>
        <strong>{value || "—"}</strong>
      </div>
  );
}

// Process monitoring table.
function ProcessTable({
                        processes,
                      }: {
  processes: ProcessInfo[];
}) {
  if (!processes.length) {
    return (
        <div className="empty-state">
          No process data available.
        </div>
    );
  }

  return (
      <div className="table-scroll">
        <table>
          <thead>
          <tr>
            <th>PID</th>
            <th>PROCESS</th>
            <th>USER</th>
            <th>STATE</th>
            <th>CPU</th>
            <th>MEMORY</th>
          </tr>
          </thead>

          <tbody>
          {processes.map((p) => (
              <tr key={p.pid}>
                <td className="pid-cell">{p.pid}</td>

                <td>
                  <strong>{p.name}</strong>
                  <div className="command-cell">{p.command}</div>
                </td>

                <td>{p.user}</td>

                <td>
                  <span className="state-pill">{p.state}</span>
                </td>

                <td>
                  {Number(p.cpuUsage ?? 0).toFixed(1)}%
                </td>

                <td>
                  {Number(p.memoryUsage ?? 0).toFixed(1)}%
                </td>
              </tr>
          ))}
          </tbody>
        </table>
      </div>
  );
}

export default App;
