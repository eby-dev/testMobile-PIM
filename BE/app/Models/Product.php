<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;

class Product extends Model
{
    protected $fillable = ['item_code', 'description', 'unit'];

    public function visits(): BelongsToMany
    {
        return $this->belongsToMany(Visit::class, 'visit_products')->withTimestamps();
    }
}
