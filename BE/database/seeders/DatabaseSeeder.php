<?php

namespace Database\Seeders;

use App\Models\Product;
use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class DatabaseSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Seed the application's database.
     */
    public function run(): void
    {
        User::updateOrCreate(
            ['email' => 'admin@pim.test'],
            ['name' => 'Admin PIM', 'password' => Hash::make('admin')],
        );

        foreach (range(1, 3) as $number) {
            User::updateOrCreate(
                ['email' => "sales{$number}@pim.test"],
                ['name' => "Sales {$number}", 'password' => Hash::make("sales{$number}")],
            );
        }

        $products = [
            ['J1.2.ALK.03', 'ALKOHOL 70% @1000 ML', 'BTL'],
            ['J4.2.PCT.02', 'PARACETAMOL SIRUP OGB @60 ML - 48 BTL', 'BTL'],
            ['J4.2.PCD.02', 'PIMTRAKOL RASA CHERRY @60 ML - 48 BTL', 'BTL'],
            ['J4.2.PLD.02', 'PIMTRAKOL RASA LEMON @60 ML - 48 BTL', 'BTL'],
            ['J5.6.PCT.01', 'PARACETAMOL 500 MG 10 STRIP @10 KAP', 'DOS'],
            ['J1.2.ALK.01', 'ALKOHOL 70% @100 ML', 'BTL'],
            ['J4.2.PPA.02', 'PIMACOLIN PLUS RASA APEL @60 ML', 'BTL'],
            ['J4.2.PMM.02', 'PIMACOLIN RASA MILK @60 ML', 'BTL'],
        ];

        foreach ($products as [$itemCode, $description, $unit]) {
            Product::updateOrCreate(
                ['item_code' => $itemCode],
                ['description' => $description, 'unit' => $unit],
            );
        }
    }
}
