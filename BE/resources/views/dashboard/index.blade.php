@extends('dashboard.layout')

@section('title', 'Ringkasan')

@section('content')
    <h1>Ringkasan</h1>
    <p class="subtitle">Data aplikasi kunjungan sales.</p>

    <section class="grid stats">
        <div class="card"><div class="stat-label">Customer</div><div class="stat-value">{{ $customerCount }}</div></div>
        <div class="card"><div class="stat-label">Produk PIM</div><div class="stat-value">{{ $productCount }}</div></div>
        <div class="card"><div class="stat-label">Total kunjungan</div><div class="stat-value">{{ $visitCount }}</div></div>
        <div class="card"><div class="stat-label">Sales dengan kunjungan</div><div class="stat-value">{{ $salesCount }}</div></div>
        <div class="card"><div class="stat-label">Kunjungan aktif</div><div class="stat-value">{{ $activeVisitCount }}</div></div>
    </section>

    <section class="grid two-col">
        <div class="card">
            <div class="toolbar" style="margin-top:0"><h2>Kunjungan terbaru</h2><a href="{{ route('dashboard.visits') }}">Lihat semua</a></div>
            <div class="table-wrap"><table>
                <thead><tr><th>Customer</th><th>Sales</th><th>Check-in</th><th>Status</th></tr></thead>
                <tbody>
                @forelse($recentVisits as $visit)
                    <tr>
                        <td><a href="{{ route('dashboard.visits.show', $visit) }}">{{ $visit->customer?->name ?? 'Customer dihapus' }}</a></td>
                        <td>{{ $visit->user?->name ?? 'Sales dihapus' }}</td>
                        <td>{{ $visit->check_in_at?->format('d/m/Y H:i') ?? '—' }}</td>
                        <td><span class="badge {{ $visit->status }}">{{ ucfirst($visit->status) }}</span></td>
                    </tr>
                @empty
                    <tr><td class="empty" colspan="4">Belum ada kunjungan.</td></tr>
                @endforelse
                </tbody>
            </table></div>
        </div>
        <div class="card">
            <h2>Aktivitas sales</h2>
            @forelse($salesPeople as $person)
                <ul class="list"><li><span>{{ $person->name }}</span><span class="muted">{{ $person->visits_count }} kunjungan</span></li></ul>
            @empty
                <p class="muted">Belum ada aktivitas sales.</p>
            @endforelse
        </div>
    </section>
@endsection
