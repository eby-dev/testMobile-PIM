package com.pim.salesvisit.data.dto.customer

data class CustomerDto(
    val id: Long,
    val name: String,
    val address: String,
    val city: String,
    val contact_person: String,
    val photo_path: String? = null,
    val photo_url: String? = null,
)

data class CustomerEnvelope(val data: CustomerDto, val message: String? = null, val possible_duplicate: Boolean = false)
data class CustomerPage(val data: List<CustomerDto>, val current_page: Int? = null, val last_page: Int? = null)
