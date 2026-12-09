package com.pim.salesvisit.data.dto.product

data class ProductDto(val id: Long, val item_code: String, val description: String, val unit: String)
data class ProductList(val data: List<ProductDto>)
