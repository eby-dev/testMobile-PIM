package com.pim.salesvisit.viewmodel.profile

import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.viewmodel.AppState
import com.pim.salesvisit.viewmodel.AppStateStore
import com.pim.salesvisit.viewmodel.FeatureViewModel

import android.app.Application

class ProfileViewModel(application: Application) : FeatureViewModel(application) {
    fun openProfile() = update { it.copy(page = AppPage.PROFILE) }
}
