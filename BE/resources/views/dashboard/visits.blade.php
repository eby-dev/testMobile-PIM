@extends('dashboard.layout')

@section('title', 'Kunjungan')

@section('content')
    <h1>Kunjungan sales</h1>
    <p class="subtitle">Riwayat check-in, check-out, dan konfirmasi produk.</p>
    <div class="card">
        <div class="toolbar">
            <strong>{{ $visits->total() }} kunjungan</strong>
            <form class="search" method="get" action="{{ route('dashboard.visits') }}">
                <input name="q" value="{{ $search }}" placeholder="Cari customer atau sales">
                <select name="status">
                    <option value="">Semua status</option>
                    <option value="active" @selected($status === 'active')>Aktif</option>
                    <option value="completed" @selected($status === 'completed')>Selesai</option>
                    <option value="cancelled" @selected($status === 'cancelled')>Dibatalkan</option>
                </select>
                <button type="submit">Terapkan</button>
            </form>
        </div>
        <div class="table-wrap"><table>
            <thead><tr><th>Customer</th><th>Sales</th><th>Check-in</th><th>Check-out</th><th>Status</th><th></th></tr></thead>
            <tbody>
            @forelse($visits as $visit)
                <tr>
                    <td>{{ $visit->customer?->name ?? 'Customer dihapus' }}</td>
                    <td>{{ $visit->user?->name ?? 'Sales dihapus' }}</td>
                    <td>{{ $visit->check_in_at?->format('d/m/Y H:i') ?? '—' }}</td>
                    <td>{{ $visit->check_out_at?->format('d/m/Y H:i') ?? '—' }}</td>
                    <td><span class="badge {{ $visit->status }}">{{ ucfirst($visit->status) }}</span></td>
                    <td><a href="{{ route('dashboard.visits.show', $visit) }}">Detail</a></td>
                </tr>
            @empty
                <tr><td class="empty" colspan="6">Data kunjungan tidak ditemukan.</td></tr>
            @endforelse
            </tbody>
        </table></div>
        <div class="pagination">{{ $visits->links() }}</div>
    </div>
@endsection
