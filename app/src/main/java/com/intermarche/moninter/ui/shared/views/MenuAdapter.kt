package com.intermarche.moninter.ui.shared.views

typealias MenuAdapter<T> = OptionsAdapter<MenuOption<T>>
data class MenuOption<out T>(val label: String,
                             val value: T)

