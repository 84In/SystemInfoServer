package vn.com.stapimex.server.web;

public final class ShadcnDashboardHtml {
    private ShadcnDashboardHtml() {
    }

    public static final String HTML = """
<!doctype html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>SystemInfoServer — shadcn/ui LAN Monitor</title>
  <script src="https://cdn.tailwindcss.com"></script>
  <style>
    :root {
      --bg: #ffffff;
      --fg: #09090b;
      --card: #ffffff;
      --muted: #f4f4f5;
      --muted-fg: #71717a;
      --border: #e4e4e7;
      --primary: #18181b;
      --primary-fg: #fafafa;
    }
    body {
      background-color: var(--bg);
      color: var(--fg);
      font-family: Inter, "Segoe UI", system-ui, -apple-system, sans-serif;
    }
    .shadcn-card {
      background: var(--card);
      border: 1px solid var(--border);
      border-radius: 0.75rem;
      box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.04);
    }
    .shadcn-btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 0.5rem;
      border-radius: 0.5rem;
      font-size: 0.875rem;
      font-weight: 500;
      height: 2.25rem;
      padding: 0 0.875rem;
      transition: all 150ms ease;
      cursor: pointer;
    }
    .shadcn-btn-primary {
      background: var(--primary);
      color: var(--primary-fg);
    }
    .shadcn-btn-primary:hover { background: #27272a; }
    .shadcn-btn-outline {
      background: #ffffff;
      color: #09090b;
      border: 1px solid var(--border);
    }
    .shadcn-btn-outline:hover { background: #f4f4f5; }
    .shadcn-input {
      height: 2.25rem;
      border-radius: 0.5rem;
      border: 1px solid var(--border);
      padding: 0 0.75rem;
      font-size: 0.875rem;
      outline: none;
    }
    .shadcn-input:focus {
      border-color: #18181b;
      box-shadow: 0 0 0 2px rgb(24 24 27 / 0.12);
    }
  </style>
</head>
<body class="min-h-screen bg-zinc-50/60">
  <div class="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8 space-y-6">
    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <div class="flex items-center gap-2.5">
          <h1 class="text-2xl font-semibold tracking-tight text-zinc-950">SystemInfoServer</h1>
          <span class="inline-flex items-center rounded-full border border-zinc-200 bg-white px-2.5 py-0.5 text-xs font-medium text-zinc-700">
            UDP 5001 · TCP 5002 · H2
          </span>
        </div>
        <p class="text-sm text-zinc-500 mt-1">Giám sát máy trạm nội bộ & chi tiết cấu hình phần cứng theo thời gian thực.</p>
      </div>
      <div class="flex flex-wrap items-center gap-2">
        <input id="targetIp" type="text" value="127.0.0.1" placeholder="IP đích (vd: 127.0.0.1)" class="shadcn-input w-40 bg-white" />
        <button id="btnPull" class="shadcn-btn shadcn-btn-primary">Kéo TCP :5002</button>
        <button id="btnRefresh" class="shadcn-btn shadcn-btn-outline">Làm mới</button>
      </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
      <div class="shadcn-card p-5">
        <div class="text-xs font-medium text-zinc-500">Tổng máy đã ghi nhận</div>
        <div id="statTotal" class="mt-2 text-2xl font-semibold text-zinc-950">0</div>
      </div>
      <div class="shadcn-card p-5">
        <div class="text-xs font-medium text-zinc-500">Đang trực tuyến (ONLINE)</div>
        <div id="statOnline" class="mt-2 text-2xl font-semibold text-emerald-600">0</div>
      </div>
      <div class="shadcn-card p-5">
        <div class="text-xs font-medium text-zinc-500">Máy đang chọn</div>
        <div id="statSelected" class="mt-2 text-base font-medium text-zinc-900 truncate">Chưa chọn máy</div>
      </div>
    </div>

    <!-- Main Grid -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-12">
      <!-- Table Card -->
      <div class="shadcn-card lg:col-span-7 overflow-hidden flex flex-col">
        <div class="border-b border-zinc-200 p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
          <div>
            <h2 class="text-base font-semibold text-zinc-900">Danh sách máy trạm</h2>
            <p class="text-xs text-zinc-500">Nhấn vào một dòng để xem đầy đủ thông số hệ thống.</p>
          </div>
          <input id="searchInput" type="text" placeholder="Lọc hostname, IP, MAC..." class="shadcn-input w-full sm:w-56" />
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-left border-collapse text-sm">
            <thead>
              <tr class="border-b border-zinc-200 bg-zinc-50/80 text-xs font-medium text-zinc-500">
                <th class="py-3 px-4">Hostname</th>
                <th class="py-3 px-4">IP</th>
                <th class="py-3 px-4">MAC</th>
                <th class="py-3 px-4">Trạng thái</th>
                <th class="py-3 px-4">Lần cuối</th>
              </tr>
            </thead>
            <tbody id="hostsBody" class="divide-y divide-zinc-100"></tbody>
          </table>
        </div>
      </div>

      <!-- Detail Card -->
      <div class="shadcn-card lg:col-span-5 flex flex-col">
        <div class="border-b border-zinc-200 p-4 flex items-center justify-between">
          <div>
            <h2 class="text-base font-semibold text-zinc-900">Chi tiết cấu hình</h2>
            <p id="detailSub" class="text-xs text-zinc-500">Beacon / phản hồi TCP 5002</p>
          </div>
          <button id="btnCopyDetail" class="shadcn-btn shadcn-btn-outline h-8 px-3 text-xs">Copy</button>
        </div>
        <pre id="detailBox" class="p-4 text-xs leading-relaxed text-zinc-800 whitespace-pre-wrap break-words font-mono bg-zinc-50/50 flex-1 min-h-[340px]">Chưa có dữ liệu chi tiết.</pre>
      </div>
    </div>
  </div>

  <script>
    let allHosts = [];
    let selectedKey = null;

    function escapeHtml(str) {
      return String(str ?? '').replace(/[&<>"']/g, s => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
      }[s]));
    }

    function render() {
      const q = document.getElementById('searchInput').value.trim().toLowerCase();
      const filtered = allHosts.filter(h =>
        !q ||
        (h.hostname || '').toLowerCase().includes(q) ||
        (h.ip || '').toLowerCase().includes(q) ||
        (h.mac || '').toLowerCase().includes(q)
      );

      document.getElementById('statTotal').textContent = allHosts.length;
      document.getElementById('statOnline').textContent = allHosts.filter(h => (h.status || '').toUpperCase() === 'ONLINE').length;

      const tbody = document.getElementById('hostsBody');
      if (!filtered.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="py-10 text-center text-sm text-zinc-400">Không có máy nào khớp bộ lọc.</td></tr>';
        return;
      }

      tbody.innerHTML = filtered.map(h => {
        const active = h.hostKey === selectedKey ? 'bg-zinc-100/90' : 'hover:bg-zinc-50';
        const isOnline = (h.status || '').toUpperCase() === 'ONLINE';
        const badge = isOnline
          ? '<span class="inline-flex items-center rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-medium text-emerald-700 ring-1 ring-inset ring-emerald-600/20">ONLINE</span>'
          : `<span class="inline-flex items-center rounded-full bg-zinc-100 px-2.5 py-0.5 text-xs font-medium text-zinc-600">${escapeHtml(h.status || 'OFFLINE')}</span>`;

        return `<tr data-key="${escapeHtml(h.hostKey)}" class="cursor-pointer transition-colors ${active}">
          <td class="py-3 px-4 font-medium text-zinc-900">${escapeHtml(h.hostname)}</td>
          <td class="py-3 px-4 font-mono text-xs text-zinc-700">${escapeHtml(h.ip)}</td>
          <td class="py-3 px-4 font-mono text-xs text-zinc-600">${escapeHtml(h.mac || '—')}</td>
          <td class="py-3 px-4">${badge}</td>
          <td class="py-3 px-4 text-xs text-zinc-500">${escapeHtml(h.lastSeen)}</td>
        </tr>`;
      }).join('');

      tbody.querySelectorAll('tr[data-key]').forEach(tr => {
        tr.addEventListener('click', () => {
          const key = tr.getAttribute('data-key');
          const found = allHosts.find(x => x.hostKey === key);
          if (found) selectHost(found);
        });
      });
    }

    function selectHost(h) {
      selectedKey = h.hostKey;
      document.getElementById('targetIp').value = h.ip || '127.0.0.1';
      document.getElementById('statSelected').textContent = `${h.hostname} (${h.ip})`;
      document.getElementById('detailSub').textContent = `Cập nhật lúc ${h.lastSeen}`;
      document.getElementById('detailBox').textContent = h.detail || '(Không có nội dung chi tiết)';
      render();
    }

    async function loadHosts() {
      const res = await fetch('/api/hosts');
      allHosts = await res.json();
      if (!selectedKey && allHosts.length > 0) {
        selectHost(allHosts[0]);
      } else {
        const cur = allHosts.find(x => x.hostKey === selectedKey);
        if (cur) {
          document.getElementById('detailBox').textContent = cur.detail || '(Không có nội dung chi tiết)';
        }
        render();
      }
    }

    async function pullTcp() {
      const ip = document.getElementById('targetIp').value.trim() || '127.0.0.1';
      const btn = document.getElementById('btnPull');
      btn.disabled = true;
      btn.textContent = 'Đang kéo...';
      try {
        const res = await fetch(`/api/pull?ip=${encodeURIComponent(ip)}`);
        const data = await res.json();
        if (data.ok) {
          document.getElementById('detailBox').textContent = data.detail;
          await loadHosts();
        } else {
          document.getElementById('detailBox').textContent = `Lỗi kéo TCP từ ${ip}: ${data.error || 'Không xác định'}`;
        }
      } catch (err) {
        document.getElementById('detailBox').textContent = `Lỗi gọi API: ${err.message}`;
      } finally {
        btn.disabled = false;
        btn.textContent = 'Kéo TCP :5002';
      }
    }

    document.getElementById('btnRefresh').addEventListener('click', loadHosts);
    document.getElementById('btnPull').addEventListener('click', pullTcp);
    document.getElementById('searchInput').addEventListener('input', render);
    document.getElementById('btnCopyDetail').addEventListener('click', () => {
      navigator.clipboard?.writeText(document.getElementById('detailBox').textContent || '');
    });

    loadHosts();
    setInterval(loadHosts, 5000);
  </script>
</body>
</html>
""";
}