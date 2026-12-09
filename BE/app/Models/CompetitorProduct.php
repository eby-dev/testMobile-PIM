<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class CompetitorProduct extends Model
{
    protected $fillable = ['visit_id', 'product_name'];

    public function visit(): BelongsTo
    {
        return $this->belongsTo(Visit::class);
    }
}
