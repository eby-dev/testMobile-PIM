<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Visit extends Model
{
    protected $fillable = [
        'user_id', 'customer_id', 'status', 'check_in_at', 'check_in_latitude', 'check_in_longitude',
        'check_out_at', 'check_out_latitude', 'check_out_longitude', 'cancellation_reason',
        'competitor_confirmed', 'pim_confirmed',
    ];

    protected function casts(): array
    {
        return [
            'check_in_at' => 'datetime',
            'check_out_at' => 'datetime',
            'competitor_confirmed' => 'boolean',
            'pim_confirmed' => 'boolean',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function customer(): BelongsTo
    {
        return $this->belongsTo(Customer::class);
    }

    public function products(): BelongsToMany
    {
        return $this->belongsToMany(Product::class, 'visit_products')->withTimestamps();
    }

    public function competitorProducts(): HasMany
    {
        return $this->hasMany(CompetitorProduct::class);
    }
}
