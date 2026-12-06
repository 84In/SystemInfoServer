import { useEffect, useState } from "react";

interface HostItem {
  hostKey: string;
  hostname: string;
  ipAddress: string;
  macAddress: string;
  status: string;
  lastSeen: string;
}

export default function App() {
  const [hosts, setHosts] = useState<HostItem[]>([]);

  useEffect(() => {
    const load = () => {
      fetch("http://127.0.0.1:8088/api/hosts")
        .then((r) => r.json())
        .then(setHosts)
        .catch(() => {});
    };
    load();
    const id = setInterval(load, 5000);
    return () => clearInterval(id);
  }, []);

  return (
    <div className="mx-auto max-w-6xl p-6 space-y-6">
      <div className="rounded-xl border bg-white p-5 shadow-sm flex items-center justify-between">
        <div>
          <h1 className="text-xl font-semibold">SystemInfoServer Monitor</h1>
          <p className="text-sm text-slate-500">Tailwind CSS + shadcn/ui style dashboard connected to H2</p>
        </div>
        <span className="rounded-full bg-emerald-100 px-3 py-1 text-xs font-medium text-emerald-700">
          {hosts.length} hosts in H2
        </span>
      </div>

      <div className="overflow-hidden rounded-xl border bg-white shadow-sm">
        <table className="w-full text-left text-sm">
          <thead className="border-b bg-slate-50 text-slate-600">
            <tr>
              <th className="px-4 py-3">Hostname</th>
              <th className="px-4 py-3">IP</th>
              <th className="px-4 py-3">MAC</th>
              <th className="px-4 py-3">Tráº¡ng thÃ¡i</th>
              <th className="px-4 py-3">Láº§n cuá»‘i</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {hosts.map((h) => (
              <tr key={h.hostKey} className="hover:bg-slate-50">
                <td className="px-4 py-3 font-medium">{h.hostname}</td>
                <td className="px-4 py-3">{h.ipAddress}</td>
                <td className="px-4 py-3">{h.macAddress || "-"}</td>
                <td className="px-4 py-3">
                  <span className="rounded-md bg-emerald-50 px-2 py-0.5 text-xs font-medium text-emerald-700 border border-emerald-200">
                    {h.status}
                  </span>
                </td>
                <td className="px-4 py-3 text-slate-500">{h.lastSeen}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}