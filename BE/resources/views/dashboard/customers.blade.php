@extends('dashboard.layout')

@section('title', 'Customer')

@section('content')
    <h1>Customer</h1>
    <p class="subtitle">Daftar customer dan ringkasan kunjungan.</p>
    <div class="card">
        <div class="toolbar">
            <strong>{{ $customers->total() }} customer</strong>
            <form class="search" method="get" action="{{ route('dashboard.customers') }}">
                <input name="q" value="{{ $search }}" placeholder="Cari nama, kota, kontak">
                <button type="submit">Cari</button>
            </form>
        </div>
        <div class="table-wrap"><table>
            <thead><tr><th>Nama</th><th>Kota</th><th>Kontak</th><th>Alamat</th><th>Dibuat oleh</th><th>Kunjungan</th></tr></thead>
            <tbody>
            @forelse($customers as $customer)
                <tr>
                    <td><div style="display:flex;align-items:center;gap:10px">
                        @if($customer->photo_url)<img class="photo" src="{{ $customer->photo_url }}" alt="">@endif
                        <strong>{{ $customer->name }}</strong>
                    </div></td>
                    <td>{{ $customer->city }}</td>
                    <td>{{ $customer->contact_person }}</td>
                    <td>{{ $customer->address }}</td>
                    <td>{{ $customer->creator?->name ?? '—' }}</td>
                    <td>{{ $customer->visits_count }}</td>
                </tr>
            @empty
                <tr><td class="empty" colspan="6">Data customer tidak ditemukan.</td></tr>
            @endforelse
            </tbody>
        </table></div>
        <div class="pagination">{{ $customers->links() }}</div>
    </div>
@endsection
