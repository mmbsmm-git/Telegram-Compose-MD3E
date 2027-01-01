package com.mmbsmm.tgcompose.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.mmbsmm.tgcompose.core.TgUi

/** Miuix (HyperOS) rendering of the same screen kit. */
class MiuixUi : TgUi {

    @Composable
    override fun Screen(
        title: String, subtitle: String?, onBack: (() -> Unit)?,
        actions: @Composable RowScope.() -> Unit,
        floatingActionButton: @Composable () -> Unit,
        drawer: (@Composable ColumnScope.() -> Unit)?,
        content: @Composable (PaddingValues) -> Unit,
    ) {
        Scaffold(
            topBar = { SmallTopAppBar(title = title) },
            content = { padding ->
                Column {
                    if (onBack != null) {
                        Row(Modifier.fillMaxWidth().clickable(onClick = onBack).padding(horizontal = 20.dp, vertical = 8.dp)) {
                            Text("‹ 返回", color = MiuixTheme.colorScheme.primary)
                        }
                    }
                    if (!subtitle.isNullOrEmpty()) {
                        Text(subtitle, color = MiuixTheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                    Box(Modifier.weight(1f)) { content(padding) }
                    Box(Modifier.align(Alignment.End).padding(16.dp)) { floatingActionButton() }
                }
            },
        )
    }

    @Composable
    override fun Section(title: String?, content: @Composable ColumnScope.() -> Unit) {
        if (title != null) Text(title, color = MiuixTheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.padding(start = 20.dp, bottom = 8.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(vertical = 4.dp), content = content)
        }
    }

    @Composable
    override fun NavRow(title: String, subtitle: String?, trailing: String?, dot: Color?, onClick: () -> Unit) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dot != null) { Box(Modifier.size(12.dp).clip(CircleShape).background(dot)); Spacer(Modifier.size(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(title, color = MiuixTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrEmpty()) Text(subtitle, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            }
            if (!trailing.isNullOrEmpty()) Text(trailing, color = MiuixTheme.colorScheme.primary)
        }
    }

    @Composable
    override fun SwitchRow(title: String, subtitle: String?, checked: Boolean, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
        SwitchPreference(
            title = title,
            summary = subtitle,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }

    @Composable
    override fun Chip(text: String, selected: Boolean, dot: Color?, onClick: () -> Unit) {
        Row(
            Modifier.clickable(onClick = onClick)
                .background(if (selected) MiuixTheme.colorScheme.primary.copy(alpha = .18f) else MiuixTheme.colorScheme.surface, shape = CircleShape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dot != null) { Box(Modifier.size(10.dp).clip(CircleShape).background(dot)); Spacer(Modifier.size(6.dp)) }
            Text(text, color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface)
        }
    }

    @Composable
    override fun Button(text: String, primary: Boolean, enabled: Boolean, onClick: () -> Unit) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                .clip(CircleShape)
                .background(if (primary) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.surface)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) { Text(text, color = if (primary) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface) }
    }

    @Composable
    override fun Edit(value: String, onValueChange: (String) -> Unit, placeholder: String) {
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Box(Modifier.padding(18.dp)) {
                if (value.isEmpty()) Text(placeholder, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = androidx.compose.ui.text.TextStyle(color = MiuixTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    @Composable
    override fun BodyText(text: String, secondary: Boolean) {
        Text(text, color = if (secondary) MiuixTheme.colorScheme.onSurfaceVariantSummary else MiuixTheme.colorScheme.onSurface)
    }
}
