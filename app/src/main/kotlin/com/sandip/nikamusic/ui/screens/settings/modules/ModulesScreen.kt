// settings → modules: a word on what modules are, nika's bar, then the looks and the js and source modules, each list dragged into order and swiped to delete

package com.sandip.nikamusic.ui.screens.settings.modules

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.sandip.nikamusic.R
import com.sandip.nikamusic.modules.ModuleEntry
import com.sandip.nikamusic.ui.component.ActionPromptDialog
import com.sandip.nikamusic.ui.component.BetaBadge
import com.sandip.nikamusic.ui.component.SubSettingsScaffold
import com.sandip.nikamusic.ui.screens.audiolab.LabColors
import com.sandip.nikamusic.ui.screens.settings.devspace.openDevUrl
import com.sandip.nikamusic.ui.theme.InterFontFamily
import com.sandip.nikamusic.viewmodels.ModulesViewModel
import kotlinx.coroutines.launch

const val ModulesRoute = "modules"
const val ModuleRoutePattern = "module/{id}"
fun moduleRoute(id: String) = "module/$id"

/** how to make a module, the guide on nika's wiki */
const val ModuleDocsUrl = "https://Sandipeyy.github.io/NikaMusic/wiki/#modules-types"

private val CardShape = RoundedCornerShape(26.dp)

@Composable
fun ModulesScreen(navController: NavController, viewModel: ModulesViewModel = hiltViewModel()) {
    val entries by viewModel.entries.collectAsState()
    val context = LocalContext.current
    var removing by remember { mutableStateOf<ModuleEntry?>(null) }
    val looks = entries.filter { it.isLookOnly }
    val sources = entries.filter { !it.isLookOnly }
    val open: (ModuleEntry) -> Unit = { navController.navigate(moduleRoute(it.id)) }
    val updating by viewModel.updating.collectAsState()
    val scope = rememberCoroutineScope()
    val update: (ModuleEntry) -> Unit = { entry -> scope.launch { context.updateModule(viewModel, entry) } }

    SubSettingsScaffold(
        title = stringResource(R.string.settings_modules_category),
        onBack = { navController.navigateUp() },
        titleBadge = { BetaBadge() },
    ) {
        ThirdPartyCard { context.openDevUrl(ModuleDocsUrl) }
        Spacer(Modifier.height(14.dp))
        ModuleSectionTitle(stringResource(R.string.modules_looks))
        if (looks.isNotEmpty()) {
            ModuleList(
                looks, onOpen = open, onRemove = { removing = it }, onReorder = { viewModel.reorder(it, looks = true) },
                updating = updating, onUpdate = update,
            )
        } else {
            Text("No installed looks.", color = Color.White.copy(alpha = 0.45f), fontSize = 13.sp)
        }

        Spacer(Modifier.height(34.dp))
        ModuleSectionTitle(stringResource(R.string.modules_sources), stringResource(R.string.modules_swipe_to_delete))
        if (sources.isNotEmpty()) {
            ModuleList(
                sources, onOpen = open, onRemove = { removing = it }, onReorder = { viewModel.reorder(it, looks = false) },
                updating = updating, onUpdate = update,
            )
        } else {
            Text("No source modules installed.", color = Color.White.copy(alpha = 0.45f), fontSize = 13.sp)
        }
        Spacer(Modifier.height(120.dp))
    }

    removing?.let { entry ->
        ActionPromptDialog(
            title = stringResource(R.string.module_remove_title, entry.module.info.name),
            onDismiss = { removing = null },
            onCancel = { removing = null },
            onConfirm = {
                viewModel.remove(entry.id)
                removing = null
            },
        ) {
            Text(stringResource(R.string.module_remove_body), fontFamily = InterFontFamily, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

/** the note that modules come from other people, with the way to the guide for making one */
@Composable
private fun ThirdPartyCard(onDocs: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(CardShape)
            .background(LabColors.Card)
            .clickable(onClick = onDocs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TwoPhones(Modifier.padding(start = 26.dp, top = 12.dp).width(84.dp).fillMaxHeight())
        Spacer(Modifier.width(18.dp))
        val docs = stringResource(R.string.modules_third_party_docs)
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.modules_third_party))
                append(' ')
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append(docs) }
            },
            fontFamily = InterFontFamily, fontSize = 12.5.sp, lineHeight = 16.sp, letterSpacing = (-0.2).sp,
            color = LabColors.Secondary,
            modifier = Modifier.weight(1f).padding(end = 18.dp),
        )
    }
}
