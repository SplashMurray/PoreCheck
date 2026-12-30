package com.porecheck.scanner.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porecheck.scanner.MainUiState
import com.porecheck.scanner.MainViewModel
import com.porecheck.scanner.domain.AnalysisResult
import com.porecheck.scanner.domain.AssessmentState
import com.porecheck.scanner.domain.CategoryAssessment
import com.porecheck.scanner.domain.Concern
import com.porecheck.scanner.domain.IngredientFinding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoreCheckApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    if (showCamera) {
        Box(Modifier.fillMaxSize()) {
            CameraScreen(
                isProcessing = uiState.isScanning,
                onBack = { if (!uiState.isScanning) showCamera = false },
                onImageCaptured = { imageProxy, frame ->
                    viewModel.processCapturedImage(imageProxy, frame) {
                        showCamera = false
                    }
                },
                onError = viewModel::showError
            )
            // Below the title bar, so camera errors are visible and do not cover the shutter.
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 88.dp)
            )
        }
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PoreCheck") },
                navigationIcon = {
                    IconButton(onClick = { showAbout = true }) {
                        Icon(Icons.Default.Info, contentDescription = "About this checker")
                    }
                },
                actions = {
                    if (uiState.inputText.isNotBlank()) {
                        IconButton(onClick = viewModel::clearAll) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        MainContent(
            modifier = Modifier.padding(innerPadding),
            uiState = uiState,
            onInputChanged = viewModel::updateInput,
            onScan = { showCamera = true },
            onPaste = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val pasted = clipboard.primaryClip
                    ?.takeIf { it.itemCount > 0 }
                    ?.getItemAt(0)
                    ?.coerceToText(context)
                    ?.toString()
                    .orEmpty()

                if (pasted.isBlank()) {
                    viewModel.showError("The clipboard does not contain ingredient text.")
                } else {
                    viewModel.updateInput(pasted)
                }
            },
            onAnalyze = viewModel::analyzeInput
        )
    }

    if (showAbout) {
        AboutDialog(
            onDismiss = { showAbout = false },
            onPrivacy = {
                showAbout = false
                showPrivacy = true
            }
        )
    }

    if (showPrivacy) {
        PrivacyDialog(onDismiss = { showPrivacy = false })
    }
}

@Composable
private fun MainContent(
    modifier: Modifier,
    uiState: MainUiState,
    onInputChanged: (String) -> Unit,
    onScan: () -> Unit,
    onPaste: () -> Unit,
    onAnalyze: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Check a cosmetic ingredient list",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        item {
            Text(
                text = "Scan the label or paste the ingredients list. Analysis runs on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "Screening only — not medical advice",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Results identify potential ingredient concerns from a local rule set. They do not diagnose acne, folliculitis, allergies, or any other condition.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = onInputChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ingredients") },
                placeholder = { Text("Water, Glycerin, Niacinamide, …") },
                minLines = 7,
                maxLines = 12,
                supportingText = {
                    Text("Separate ingredients with commas, semicolons, or line breaks.")
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onScan,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Scan label")
                }

                OutlinedButton(
                    onClick = onPaste,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Paste")
                }
            }
        }

        item {
            Button(
                onClick = onAnalyze,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.inputText.isNotBlank()
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Analyse ingredients")
            }
        }

        if (uiState.isScanning) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Reading label…",
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        uiState.analysis?.let { result ->
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }
            item {
                ResultsHeader(result)
            }
            item {
                AssessmentCard(result.poreClogging)
            }
            item {
                AssessmentCard(result.acneCompatibility)
            }
            item {
                AssessmentCard(result.fungalAcneCompatibility)
            }

            if (result.unrecognizedIngredients.isNotEmpty()) {
                item {
                    UnrecognizedCard(result.unrecognizedIngredients)
                }
            }

            val hasClearResult = result.poreClogging.state == AssessmentState.NO_LISTED_FLAGS
            if (result.findings.isEmpty() && hasClearResult) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "No listed concerns found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "This means the ingredients did not match the app's local rule set. It does not prove that the product will be suitable for every person.",
                                modifier = Modifier.padding(top = 6.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (result.findings.isNotEmpty()) {
                item {
                    Text(
                        text = "Flagged ingredients",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(
                    items = result.findings,
                    key = { finding -> finding.ingredient.lowercase() }
                ) { finding ->
                    FindingCard(finding)
                }
            }

            item {
                DisclaimerCard()
            }
        }
    }
}

@Composable
private fun ResultsHeader(result: AnalysisResult) {
    Column {
        Text(
            text = "Analysis",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${result.ingredients.size} ingredients read • ${result.findings.size} flagged • ${result.unrecognizedIngredients.size} not recognised",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AssessmentCard(assessment: CategoryAssessment) {
    val containerColor = when (assessment.state) {
        AssessmentState.CAUTION -> MaterialTheme.colorScheme.tertiaryContainer
        AssessmentState.NO_LISTED_FLAGS -> MaterialTheme.colorScheme.secondaryContainer
        AssessmentState.NOT_ENOUGH_INFORMATION -> MaterialTheme.colorScheme.surfaceVariant
    }
    val icon = when (assessment.state) {
        AssessmentState.CAUTION -> Icons.Default.WarningAmber
        AssessmentState.NO_LISTED_FLAGS -> Icons.Default.CheckCircle
        AssessmentState.NOT_ENOUGH_INFORMATION -> Icons.Default.Info
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = assessment.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = assessment.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (assessment.flaggedCount > 0) {
                    Text(
                        text = "${assessment.flaggedCount} ingredient${if (assessment.flaggedCount == 1) "" else "s"} flagged",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UnrecognizedCard(names: List<String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Not recognised (${names.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = names.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "The app has no information about these names. That does not mean they are free of concerns. Check for spelling or scanning errors.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun FindingCard(finding: IngredientFinding) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = finding.ingredient,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Matched: ${finding.matchedRule}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )

            finding.concerns.forEach { concern ->
                ConcernRow(
                    concern = concern,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun ConcernRow(concern: Concern, modifier: Modifier = Modifier) {
    Column(modifier) {
        AssistChip(
            onClick = {},
            label = { Text("${concern.type.displayName} • ${concern.level.displayName}") }
        )
        Text(
            text = concern.reason,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun DisclaimerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Important limitation",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "This is a screening tool, not a medical diagnosis. Ingredient concentration, formulation, contact time, allergies, and personal response can change how a product behaves. Patch-test new products and seek clinical advice for persistent acne or folliculitis.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun AboutDialog(
    onDismiss: () -> Unit,
    onPrivacy: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("About PoreCheck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PoreCheck uses on-device OCR and a local, transparent ingredient rule set.")
                Text("Photos are processed in memory and are not uploaded or retained by this app.")
                Text("A result of “no listed flags” is not a guarantee that a product is non-comedogenic, acne-safe, or fungal-acne-safe.")
                Text("PoreCheck is not a medical device and does not diagnose, treat, cure, or prevent any medical condition.")
            }
        },
        dismissButton = {
            TextButton(onClick = onPrivacy) {
                Text("Privacy policy")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun PrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Privacy policy") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Text("Effective date: 13 July 2026") }
                item { Text("PoreCheck processes ingredient text and camera images only on the device. The app does not transmit, sell, share, or retain ingredient lists or photographs.") }
                item { Text("Camera access is used only when you choose Scan label. Captured images are processed in memory for on-device text recognition and are not saved by PoreCheck.") }
                item { Text("PoreCheck has no account system, advertising, analytics, cloud storage, or internet permission. It does not collect personal or health data.") }
                item { Text("You can remove any text shown in the app using Clear, or remove all app data by uninstalling PoreCheck.") }
                item { Text("Privacy questions can be sent to the developer contact shown on PoreCheck’s Google Play listing.") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
