package com.overshoot.moneygoalapp.component.scanbill.ui

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.overshoot.moneygoalapp.component.home.stateholder.viewmodel.HomeTransactionViewModel
import com.overshoot.moneygoalapp.component.home.uistatemodel.CategoryUIState
import com.overshoot.moneygoalapp.component.home.upstreamdatamodel.AddTransactionData
import com.overshoot.moneygoalapp.component.scanbill.stateholder.ScanBillStateHolder
import com.overshoot.moneygoalapp.component.scanbill.stateholder.ScanBillStatus
import com.overshoot.moneygoalapp.component.scanbill.stateholder.ScanBillViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

private fun suggestCategory(description: String): String? {
    val lower = description.lowercase()
    return when {
        Regex("coffee|cafe|starbuck|restaurant|food|lunch|dinner|breakfast|pizza|burger|sushi|eat|groceri").containsMatchIn(lower) -> "Food"
        Regex("uber|taxi|bus|train|grab|mrt|transport|fuel|gas|petrol|parking|lyft").containsMatchIn(lower) -> "Transport"
        Regex("electric|water|wifi|internet|phone|bill|utility|rent|insurance|subscription").containsMatchIn(lower) -> "Bills"
        Regex("amazon|shop|mall|lazada|shopee|cloth|shirt|shoe|buy|purchase|market").containsMatchIn(lower) -> "Shopping"
        else -> null
    }
}

@Composable
fun ScanBillScreen(scanBillViewModel: ScanBillViewModel) {
    val activityResult = LocalActivityResultRegistryOwner.current?.activityResultRegistry
    val context = LocalContext.current
    val stateHolder = remember {
        activityResult?.let {
            ScanBillStateHolder(activity = it, contentResolver = context.contentResolver)
        }
    }
    val uiState = scanBillViewModel.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(Unit) {
        stateHolder?.image?.collectLatest {
            if (scanBillViewModel.imageInfo == null || scanBillViewModel.imageInfo != stateHolder.image.value) {
                scanBillViewModel.collectImage(it)
            }
        }
    }
    LaunchedEffect(Unit) {
        scanBillViewModel.loadCollectedImage()?.also { image ->
            stateHolder?.loadCachePhoto(image)
        }
    }

    AddExpenseContent(
        stateHolder = stateHolder,
        scanStatus = uiState.status,
        onSubmitScan = { scanBillViewModel.submitImage() }
    )
}

@Composable
private fun AddExpenseContent(
    stateHolder: ScanBillStateHolder?,
    scanStatus: ScanBillStatus,
    onSubmitScan: () -> Unit
) {
    val homeTransactionViewModel: HomeTransactionViewModel = koinViewModel()
    val categories by homeTransactionViewModel.categoryList.collectAsStateWithLifecycle()

    var amountText by remember { mutableStateOf("") }
    var descriptionText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CategoryUIState?>(null) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    val suggestedCategory = remember(descriptionText) { suggestCategory(descriptionText) }

    LaunchedEffect(Unit) {
        homeTransactionViewModel.getAllCategory()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F5))
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Expense",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Scan Receipt Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 2.dp,
                    color = Color(0xFF5B4FCF).copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp)
                )
                .background(Color(0xFFF0EEFF))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "\uD83D\uDCF7", fontSize = 32.sp)
                Text(
                    text = "Scan Receipt",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Text(
                    text = "Use AI to automatically extract expense details",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                when (scanStatus) {
                    ScanBillStatus.PREPARING, ScanBillStatus.LOADING, ScanBillStatus.ANALYZING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color(0xFF5B4FCF),
                            strokeWidth = 3.dp
                        )
                    }
                    else -> {
                        Button(
                            onClick = { stateHolder?.choosePhoto() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFF5B4FCF))
                        ) {
                            Text(
                                text = "\uD83D\uDCF7  Scan Receipt",
                                color = Color(0xFF5B4FCF),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Amount Field
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Amount *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("0.00", fontSize = 28.sp, color = Color.LightGray) },
                    prefix = { Text("$ ", fontSize = 20.sp, color = Color.Gray) },
                    textStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Description Field
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Description *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = descriptionText,
                    onValueChange = { descriptionText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Starbucks Coffee") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                if (suggestedCategory != null && descriptionText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF0EEFF), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "\u2728", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AI Suggestion",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF5B4FCF)
                            )
                            Text(
                                text = "This looks like a $suggestedCategory expense",
                                fontSize = 12.sp,
                                color = Color(0xFF5B4FCF)
                            )
                        }
                    }
                }
            }
        }

        // Category
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: suggestedCategory ?: "Select category",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            TextButton(onClick = { showCategoryDropdown = true }) {
                                Text("\u25BC", fontSize = 12.sp, color = Color.Gray)
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    DropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategory = category
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Save Button
        Button(
            onClick = {
                val amount = amountText.toDoubleOrNull() ?: 0.0
                val category = selectedCategory ?: categories.firstOrNull {
                    it.name == suggestedCategory
                }
                if (amount > 0 && descriptionText.isNotBlank()) {
                    homeTransactionViewModel.addTransaction(
                        AddTransactionData(
                            name = descriptionText,
                            categoryId = category?.id ?: "",
                            remark = "",
                            type = "Expense",
                            value = amount
                        )
                    )
                    amountText = ""
                    descriptionText = ""
                    selectedCategory = null
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B4FCF)),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text(
                text = "Save Expense",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
