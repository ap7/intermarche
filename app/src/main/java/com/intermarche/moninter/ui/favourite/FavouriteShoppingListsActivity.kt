package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class FavouriteShoppingListsActivity : ShoppingCartToolbarActivity(R.layout.favourite_shopping_lists_activity, Type.FAVOURITES) {

    @Inject
    lateinit var favouriteListsViewModelFactory: FavouriteListsViewModelFactory

    private lateinit var favouriteListsViewModel: FavouriteListsViewModel

    private val bindings by bind<com.intermarche.moninter.databinding.FavouriteShoppingListsActivityBinding>(R.id.shopping_list_layout)

    companion object {
        fun createIntent(source: Context) = source.intentFor<FavouriteShoppingListsActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        favouriteListsViewModel = getViewModel {
            favouriteListsViewModelFactory.supply {
                goTo(FavouriteShoppingListDetailsActivity.createIntent(this, it.listId, it.libelle))
            }
        }
        bindings.model = favouriteListsViewModel
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
        }
        return true
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(FavouriteActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }
}
