package com.porecheck.scanner.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porecheck.scanner.MainViewModel
import com.porecheck.scanner.domain.CategoryAssessment

@Composable
fun PoreCheckApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val clipboard = LocalClipboardManager.current
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text("PoreCheck", style=MaterialTheme.typography.headlineLarge)
            Text("Scan a label or paste the ingredients list. Analysis runs on your phone.", style=MaterialTheme.typography.bodyLarge)
            OutlinedTextField(value=state.inputText, onValueChange=vm::updateInput, modifier=Modifier.fillMaxWidth().heightIn(min=150.dp), label={Text("Ingredients list")}, placeholder={Text("Water, Glycerin, Niacinamide…")})
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={ clipboard.getText()?.text?.let(vm::updateInput) }, modifier=Modifier.weight(1f)) { Icon(Icons.Default.ContentPaste,null); Spacer(Modifier.width(6.dp)); Text("Paste") }
                Button(onClick=vm::analyzeInput, modifier=Modifier.weight(1f)) { Text("Analyse ingredients") }
            }
            state.errorMessage?.let { Text(it, color=MaterialTheme.colorScheme.error) }
            state.analysis?.let { result ->
                Text("Screening results", style=MaterialTheme.typography.titleLarge)
                AssessmentCard("Pore-clogging",result.poreClogging)
                AssessmentCard("Acne-prone skin",result.acneCompatibility)
                AssessmentCard("Fungal-acne",result.fungalAcneCompatibility)
                Text("Ingredients recognised: ${result.ingredients.size}", style=MaterialTheme.typography.titleMedium)
                result.findings.forEach { finding ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text(finding.ingredient,style=MaterialTheme.typography.titleMedium)
                            finding.concerns.forEach { concern -> Text("${concern.type.displayName} · ${concern.level.displayName}: ${concern.reason}") }
                        }
                    }
                }
                Text("These are ingredient-level screening flags, not medical advice or guarantees about the finished product.",style=MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun AssessmentCard(title:String, assessment:CategoryAssessment) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            Text(assessment.title,style=MaterialTheme.typography.bodyLarge)
            Text(assessment.detail,style=MaterialTheme.typography.bodySmall)
        }
    }
}
