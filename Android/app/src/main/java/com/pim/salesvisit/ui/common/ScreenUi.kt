package com.pim.salesvisit.ui.commonimport com.pim.salesvisit.R

import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.MainViewModel

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glideimport com.google.android.material.card.MaterialCardView
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun addCard(parent: LinearLayout, title: String, detail: String, action: () -> Unit) {
    val context = parent.context
    val card = MaterialCardView(context).apply {
        radius = context.resources.displayMetrics.density * 14
        cardElevation = context.resources.displayMetrics.density
        setContentPadding(18, 10, 18, 10)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = (context.resources.displayMetrics.density * 10).toInt()
        }
        setOnClickListener { action() }
    }
    val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    content.addView(TextView(context).apply { text = title; textSize = 17f; setTypeface(typeface, android.graphics.Typeface.BOLD) })
    content.addView(TextView(context).apply { text = detail; textSize = 14f; setTextColor(ContextCompat.getColor(context, R.color.pim_secondary)) })
    card.addView(content)
    parent.addView(card)
}

internal fun bindRemoteImage(url: String?, target: android.widget.ImageView) {
    if (url.isNullOrBlank()) {
        Glide.with(target).clear(target)        target.visibility = View.GONE
        return
    }
    target.visibility = View.VISIBLE
    val imageUrl = if (url.startsWith("http://") || url.startsWith("https://")) {        url    } else {        val baseUrl = java.net.URL(com.pim.salesvisit.BuildConfig.API_BASE_URL)        val photoPath = url.trimStart('/').removePrefix("api/")            .let { if (it.startsWith("storage/")) it else "storage/$it" }        java.net.URL(baseUrl, "/$photoPath").toString()    }    Glide.with(target).load(imageUrl).into(target)}

internal fun String.formatJakarta(): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        .format(Instant.parse(this).atZone(ZoneId.of("Asia/Jakarta")))
}.getOrDefault(replace('T', ' ').take(16))
