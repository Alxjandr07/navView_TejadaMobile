package com.example.navview_tejadamobile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var drawer: DrawerLayout
    private lateinit var toolbar: MaterialToolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawer = findViewById(R.id.drawer_layout)
        toolbar = findViewById(R.id.toolbar)

        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        configurarNavegacion(host.navController)
        configurarBotonAtras()
        configurarMenuToolbar()
        ajustarInsets()
    }

    /** Conecta la Toolbar y el menú lateral con el grafo de navegación. */
    private fun configurarNavegacion(navController: NavController) {
        // Destinos principales: muestran la hamburguesa en lugar de la flecha
        val principales = setOf(
            R.id.homeFragment,
            R.id.clientesFragment,
            R.id.productosFragment,
            R.id.noticiasFragment,
            R.id.revistasFragment,
            R.id.videosFragment,
            R.id.tiktokFragment
        )
        val config = AppBarConfiguration(principales, drawer)
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(
            findViewById<NavigationView>(R.id.nav_view), navController
        )
    }

    /** Si el menú lateral está abierto, "Atrás" lo cierra antes de salir. */
    private fun configurarBotonAtras() {
        val cerrarMenu = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, cerrarMenu)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                cerrarMenu.isEnabled = slideOffset > 0f
            }

            override fun onDrawerClosed(drawerView: View) {
                cerrarMenu.isEnabled = false
            }
        })
        cerrarMenu.isEnabled = drawer.isDrawerVisible(GravityCompat.START)
    }

    private fun configurarMenuToolbar() {
        toolbar.inflateMenu(R.menu.toolbar_menu)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_info) {
                Toast.makeText(this, R.string.toast_info, Toast.LENGTH_SHORT).show()
                true
            } else {
                false
            }
        }
    }

    /** Evita que las barras del sistema tapen el contenido. */
    private fun ajustarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_content)) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }
    }
}
