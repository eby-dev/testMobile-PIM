@extends('dashboard.layout')

@section('title', 'Detail kunjungan')

@section('content')
    <p class="subtitle"><a href="{{ route('dashboard.visits') }}">← Kembali ke kunjungan</a></p>
    <h1>Detail kunjungan #{{ $visit->id }}</h1>
    <p class="subtitle">{{ $visit->customer?->name ?? 'Customer dihapus' }} · {{ $visit->check_in_at?->format('d/m/Y') ?? '—' }}</p>

    <section class="grid two-col">
        <div class="card">
            <h2>Informasi kunjungan</h2>
            <dl class="detail-grid">
                <dt>Status</dt><dd><span class="badge {{ $visit->status }}">{{ ucfirst($visit->status) }}</span></dd>
                <dt>Sales</dt><dd>{{ $visit->user?->name ?? 'Sales dihapus' }}</dd>
                <dt>Customer</dt><dd>{{ $visit->customer?->name ?? 'Customer dihapus' }}</dd>
                <dt>Check-in</dt><dd>{{ $visit->check_in_at?->format('d/m/Y H:i:s') ?? '—' }}</dd>
                <dt>Lokasi check-in</dt><dd>{{ $visit->check_in_latitude }}, {{ $visit->check_in_longitude }}</dd>
                <dt>Check-out</dt><dd>{{ $visit->check_out_at?->format('d/m/Y H:i:s') ?? '—' }}</dd>
                <dt>Lokasi check-out</dt><dd>{{ $visit->check_out_latitude ?? '—' }}, {{ $visit->check_out_longitude ?? '—' }}</dd>
                <dt>Konfirmasi produk PIM</dt><dd>{{ $visit->pim_confirmed ? 'Ya' : 'Belum' }}</dd>
                <dt>Konfirmasi kompetitor</dt><dd>{{ $visit->competitor_confirmed ? 'Ya' : 'Belum' }}</dd>
                @if($visit->cancellation_reason)<dt>Alasan pembatalan</dt><dd>{{ $visit->cancellation_reason }}</dd>@endif
            </dl>
        </div>
        <div class="grid">
            <div class="card">
                <h2>Produk PIM yang dijual</h2>
                @forelse($visit->products as $product)
                    <ul class="list"><li><span>{{ $product->description }}</span><span class="muted">{{ $product->item_code }}</span></li></ul>
                @empty
                    <p class="muted">Tidak ada produk PIM dicatat.</p>
                @endforelse
            </div>
            <div class="card">
                <h2>Produk kompetitor</h2>
                @forelse($visit->competitorProducts as $product)
                    <ul class="list"><li>{{ $product->product_name }}</li></ul>
                @empty
                    <p class="muted">Tidak ada produk kompetitor dicatat.</p>
                @endforelse
            </div>
        </div>
    </section>
@endsection
