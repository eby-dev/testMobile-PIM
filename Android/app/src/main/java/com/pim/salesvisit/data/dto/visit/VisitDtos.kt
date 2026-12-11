package com.pim.salesvisit.data.dto.visit

import com.pim.salesvisit.data.dto.customer.CustomerDto
import com.pim.salesvisit.data.dto.product.ProductDto

data class VisitDto(
    val id: Long,
    val user_id: Long,
    val customer_id: Long,
    val status: String,
    val check_in_at: String,
    val check_in_latitude: Double,
    val check_in_longitude: Double,
    val check_out_at: String? = null,
    val check_out_latitude: Double? = null,
    val check_out_longitude: Double? = null,
    val cancellation_reason: String? = null,
    val competitor_confirmed: Boolean = false,
    val pim_confirmed: Boolean = false,
    val customer: CustomerDto? = null,
    val products: List<ProductDto> = emptyList(),
    val competitor_products: List<CompetitorProductDto> = emptyList(),
)

data class CompetitorProductDto(val id: Long, val product_name: String)
data class VisitEnvelope(val data: VisitDto?, val message: String? = null)
data class VisitPage(
    val data: List<VisitDto>,
    val current_page: Int? = null,
    val last_page: Int? = null,
)
data class CheckInRequest(val customer_id: Long, val latitude: Double, val longitude: Double)
data class CoordinatesRequest(val latitude: Double, val longitude: Double)
data class CancelVisitRequest(val reason: String)
data class SaveVisitProductsRequest(
    val competitor_confirmed: Boolean,
    val competitor_products: List<String>,
    val pim_confirmed: Boolean,
    val product_ids: List<Long>,
)

