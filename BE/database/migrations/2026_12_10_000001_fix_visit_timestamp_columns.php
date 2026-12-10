<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Support\Facades\DB;

return new class extends Migration
{
    public function up(): void
    {
        DB::statement('ALTER TABLE visits MODIFY check_in_at DATETIME NOT NULL, MODIFY check_out_at DATETIME NULL');

        // Older MariaDB versions can implicitly update the first TIMESTAMP
        // column whenever any field in the row changes. In affected visit
        // rows, created_at still contains the original check-in time.
        DB::table('visits')
            ->whereNotNull('created_at')
            ->whereColumn('check_in_at', 'updated_at')
            ->update(['check_in_at' => DB::raw('created_at')]);
    }

    public function down(): void
    {
        DB::statement("ALTER TABLE visits MODIFY check_in_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, MODIFY check_out_at TIMESTAMP NULL DEFAULT NULL");
    }
};
