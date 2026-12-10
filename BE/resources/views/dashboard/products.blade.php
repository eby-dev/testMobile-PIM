@extends('dashboard.layout')

@section('title', 'Produk PIM')

@section('content')
    <h1>Produk PIM</h1>
    <p class="subtitle">Daftar produk yang tersedia pada aplikasi.</p>
    <div class="card">
        <div class="toolbar">
            <strong>{{ $products->total() }} produk</strong>
            <form class="search" method="get" action="{{ route('dashboard.products') }}">
                <input name="q" value="{{ $search }}" placeholder="Cari kode atau nama produk">
                <button type="submit">Cari</button>
            </form>
        </div>
        <div class="table-wrap"><table>
            <thead><tr><th>Kode barang</th><th>Nama produk</th><th>Satuan</th><th>Ditambahkan</th></tr></thead>
            <tbody>
            @forelse($products as $product)
                <tr><td>{{ $product->item_code }}</td><td>{{ $product->description }}</td><td>{{ $product->unit }}</td><td>{{ $product->created_at?->format('d/m/Y') ?? '—' }}</td></tr>
            @empty
                <tr><td class="empty" colspan="4">Data produk tidak ditemukan.</td></tr>
            @endforelse
            </tbody>
        </table></div>
        <div class="pagination">{{ $products->links() }}</div>
    </div>
@endsection
