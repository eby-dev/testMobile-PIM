package com.pim.salesvisit.ui.navigation

import com.pim.salesvisit.R

import com.pim.salesvisit.ui.common.StateFragment
import com.pim.salesvisit.ui.common.LocationStateFragment
import com.pim.salesvisit.viewmodel.MainViewModel
import com.pim.salesvisit.viewmodel.AppPage
import com.pim.salesvisit.ui.auth.LoginFragment
import com.pim.salesvisit.ui.dashboard.DashboardFragment
import com.pim.salesvisit.ui.customer.CustomerListFragment
import com.pim.salesvisit.ui.customer.CustomerDetailFragment
import com.pim.salesvisit.ui.customer.CustomerFormFragment
import com.pim.salesvisit.ui.visit.ActiveVisitFragment
import com.pim.salesvisit.ui.visit.VisitHistoryFragment
import com.pim.salesvisit.ui.visit.VisitDetailFragment
import com.pim.salesvisit.ui.profile.ProfileFragment

import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.pim.salesvisit.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private var currentPage: AppPage? = null
    private var lastMessage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureSystemBars()
        configureNavigation()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = navigateBack()
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    if (currentPage != state.page) showPage(state.page)
                    binding.progressBar.visibility = if (state.loading) android.view.View.VISIBLE else android.view.View.GONE
                    if (!state.message.isNullOrBlank() && state.message != lastMessage) {
                        lastMessage = state.message
                        Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        viewModel.initialize()
    }

    private fun configureSystemBars() {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        ViewCompat.setOnApplyWindowInsetsListener(binding.activityRoot) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = if (currentPage == AppPage.LOGIN) maxOf(bars.bottom, imeBottom) else 0,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.activityRoot)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
    }

    private fun configureNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> viewModel.backToDashboard()
                R.id.nav_customers -> viewModel.openCustomers()
                R.id.nav_history -> viewModel.openHistory()
                R.id.nav_profile -> viewModel.openProfile()
            }
            true
        }
        binding.toolbar.setNavigationOnClickListener { navigateBack() }
    }

    private fun showPage(page: AppPage) {
        currentPage = page
        ViewCompat.requestApplyInsets(binding.activityRoot)
        binding.toolbar.visibility = if (page == AppPage.LOGIN) android.view.View.GONE else android.view.View.VISIBLE
        binding.bottomNavigation.visibility = if (page == AppPage.LOGIN) android.view.View.GONE else android.view.View.VISIBLE
        binding.toolbar.title = when (page) {
            AppPage.LOGIN -> ""
            AppPage.DASHBOARD -> "Beranda"
            AppPage.CUSTOMERS -> "Customer"
            AppPage.CUSTOMER_DETAIL -> "Detail customer"
            AppPage.CUSTOMER_FORM -> if (viewModel.state.value.editingCustomer == null) "Tambah customer" else "Edit customer"
            AppPage.ACTIVE_VISIT -> "Kunjungan aktif"
            AppPage.HISTORY -> "Riwayat kunjungan"
            AppPage.VISIT_DETAIL -> "Detail kunjungan"
            AppPage.PROFILE -> "Profil"
        }
        val hasBack = page in setOf(AppPage.CUSTOMER_DETAIL, AppPage.CUSTOMER_FORM, AppPage.ACTIVE_VISIT, AppPage.VISIT_DETAIL)
        binding.toolbar.navigationIcon = if (hasBack) getDrawable(R.drawable.ic_arrow_back) else null
        val selectedItem = when (page) {
            AppPage.DASHBOARD, AppPage.ACTIVE_VISIT -> R.id.nav_home
            AppPage.CUSTOMERS, AppPage.CUSTOMER_DETAIL, AppPage.CUSTOMER_FORM -> R.id.nav_customers
            AppPage.HISTORY, AppPage.VISIT_DETAIL -> R.id.nav_history
            AppPage.PROFILE -> R.id.nav_profile
            else -> null
        }
        selectedItem?.let { binding.bottomNavigation.menu.findItem(it)?.isChecked = true }

        val tag = "screen:${page.name}"
        if (supportFragmentManager.findFragmentById(R.id.fragmentContainer)?.tag == tag) return
        val fragment = when (page) {
            AppPage.LOGIN -> LoginFragment()
            AppPage.DASHBOARD -> DashboardFragment()
            AppPage.CUSTOMERS -> CustomerListFragment()
            AppPage.CUSTOMER_DETAIL -> CustomerDetailFragment()
            AppPage.CUSTOMER_FORM -> CustomerFormFragment()
            AppPage.ACTIVE_VISIT -> ActiveVisitFragment()
            AppPage.HISTORY -> VisitHistoryFragment()
            AppPage.VISIT_DETAIL -> VisitDetailFragment()
            AppPage.PROFILE -> ProfileFragment()
        }
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragmentContainer, fragment, tag)
        }
    }

    private fun navigateBack() {
        when (viewModel.state.value.page) {
            AppPage.LOGIN, AppPage.DASHBOARD -> finish()
            AppPage.CUSTOMERS, AppPage.HISTORY, AppPage.PROFILE -> viewModel.backToDashboard()
            AppPage.CUSTOMER_DETAIL -> viewModel.openCustomers()
            AppPage.CUSTOMER_FORM -> viewModel.state.value.editingCustomer?.let(viewModel::showCustomer) ?: viewModel.openCustomers()
            AppPage.ACTIVE_VISIT -> viewModel.backToDashboard()
            AppPage.VISIT_DETAIL -> viewModel.openHistory()
        }
    }
}
