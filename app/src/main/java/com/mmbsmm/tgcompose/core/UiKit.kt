package com.mmbsmm.tgcompose.core

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * One screen API, two real implementations. Every screen is written once against
 * this kit; M3eUi renders it with Material 3 Expressive components and MiuixUi
 * with miuix (HyperOS) components. Switching the appearance swaps the kit.
 */
interface TgUi {

    @Composable
    fun Screen(
        title: String,
        subtitle: String? = null,
        onBack: (() -> Unit)? = null,
        actions: @Composable RowScope.() -> Unit = {},
        floatingActionButton: @Composable () -> Unit = {},
        drawer: (@Composable ColumnScope.() -> Unit)? = null,
        content: @Composable (PaddingValues) -> Unit,
    )

    @Composable
    fun Section(title: String? = null, content: @Composable ColumnScope.() -> Unit)

    @Composable
    fun NavRow(title: String, subtitle: String? = null, trailing: String? = null, dot: Color? = null, onClick: () -> Unit)

    @Composable
    fun SwitchRow(title: String, subtitle: String? = null, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit)

    @Composable
    fun Chip(text: String, selected: Boolean, dot: Color? = null, onClick: () -> Unit)

    @Composable
    fun Button(text: String, primary: Boolean = true, enabled: Boolean = true, onClick: () -> Unit)

    @Composable
    fun Edit(value: String, onValueChange: (String) -> Unit, placeholder: String)

    @Composable
    fun BodyText(text: String, secondary: Boolean = false)
}

val LocalTgUi = staticCompositionLocalOf<TgUi> { error("No TgUi provided") }
