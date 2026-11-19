package com.example.spartanlink.ui.screens

import com.example.spartanlink.ui.components.ConnectionBanner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.PillChip
import com.example.spartanlink.ui.components.ScreenTitleBar
import com.example.spartanlink.ui.components.SpartanButton
import com.example.spartanlink.ui.components.SpartanOutlinedButton
import com.example.spartanlink.ui.components.rememberMessageHost
import com.example.spartanlink.ui.theme.FoundGreen
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.util.DateUtils
import com.example.spartanlink.util.ImageUtils
import kotlinx.coroutines.launch

private const val MAX_NAME_LENGTH = 60
private const val MAX_DESCRIPTION_LENGTH = 500
private const val MAX_LOCATION_LENGTH = 80

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateItemScreen(
    userId: String,
    userName: String,
    onSubmit: (Item) -> String,
    onViewItem: (String) -> Unit,
    onBack: () -> Unit,
    initialItem: Item? = null,
    snackbarMessage: String? = null,
    onSnackbarShown: () -> Unit = {}
) {
    val isEditing = initialItem != null
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var itemType by rememberSaveable { mutableStateOf(initialItem?.itemType ?: Item.LOST) }
    var itemName by rememberSaveable { mutableStateOf(initialItem?.itemName.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(initialItem?.description.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(initialItem?.category.orEmpty()) }
    var location by rememberSaveable { mutableStateOf(initialItem?.location.orEmpty()) }
    var dateMillis by rememberSaveable {
        mutableLongStateOf(
            initialItem?.dateReported?.takeIf { it > 0L } ?: DateUtils.todayUtcMillis()
        )
    }

    // Photos can be large strings, so they are kept out of saved instance state.
    var photoBase64 by remember { mutableStateOf(initialItem?.photoBase64) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var savedItemId by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = rememberMessageHost(snackbarMessage, onSnackbarShown)

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true

                val encoded = ImageUtils.uriToBase64(context, uri)

                if (encoded != null) {
                    photoBase64 = encoded
                    errorMessage = null
                } else {
                    errorMessage = "Couldn't use that photo. Please try a different one."
                }

                isProcessingPhoto = false
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {

            ScreenTitleBar(
                title = if (isEditing) "Edit Report" else "Report an Item",
                onBack = onBack
            )

            ConnectionBanner()

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PillChip(
                    label = "I lost something",
                    selected = itemType == Item.LOST,
                    onClick = { itemType = Item.LOST },
                    modifier = Modifier.weight(1f)
                )

                PillChip(
                    label = "I found something",
                    selected = itemType == Item.FOUND,
                    onClick = { itemType = Item.FOUND },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(enabled = !isProcessingPhoto) {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                when {
                    isProcessingPhoto -> CircularProgressIndicator(color = SpartanRed)

                    photoBase64 != null -> {
                        ItemPhoto(
                            base64 = photoBase64,
                            modifier = Modifier.fillMaxSize(),
                            requestedSize = 800
                        )

                        Surface(
                            onClick = { photoBase64 = null },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove photo",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Tap to add photo (optional)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ----- Details -----
            FieldLabel("Item Name")
            OutlinedTextField(
                value = itemName,
                onValueChange = {
                    itemName = it.take(MAX_NAME_LENGTH)
                    errorMessage = null
                },
                placeholder = { Text("e.g. Black wallet") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors()
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel("Description")
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it.take(MAX_DESCRIPTION_LENGTH)
                    errorMessage = null
                },
                placeholder = {
                    Text(
                        if (itemType == Item.FOUND) {
                            "Describe it without giving away details only the owner would know"
                        } else {
                            "Color, brand, marks, what's inside..."
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors()
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel("Category")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Item.CATEGORIES.forEach { option ->
                    PillChip(
                        label = option,
                        selected = category == option,
                        onClick = {
                            category = option
                            errorMessage = null
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel(if (itemType == Item.FOUND) "Where was it found?" else "Where was it lost?")
            OutlinedTextField(
                value = location,
                onValueChange = {
                    location = it.take(MAX_LOCATION_LENGTH)
                    errorMessage = null
                },
                placeholder = { Text("e.g. Library, CICS Building") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors()
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel(if (itemType == Item.FOUND) "Date Found" else "Date Lost")
            Box {
                OutlinedTextField(
                    value = DateUtils.formatDate(dateMillis),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            SpartanButton(
                text = if (isEditing) "Save Changes" else "Post Item",
                enabled = !isProcessingPhoto && savedItemId == null,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    when {
                        itemName.isBlank() -> errorMessage = "Please enter the item name."
                        description.isBlank() -> errorMessage = "Please add a short description."
                        category.isBlank() -> errorMessage = "Please choose a category."
                        location.isBlank() -> errorMessage = "Please enter the location."
                        userId.isBlank() -> errorMessage = "You must be logged in to post an item."
                        else -> {
                            val base = initialItem ?: Item()

                            val item = base.copy(
                                userId = if (isEditing) base.userId else userId,
                                userName = if (isEditing) base.userName else userName.ifBlank { "Student" },
                                itemName = itemName.trim(),
                                description = description.trim(),
                                category = category,
                                location = location.trim(),
                                dateReported = dateMillis,
                                photoBase64 = photoBase64,
                                itemType = itemType
                            )

                            savedItemId = onSubmit(item)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            SpartanOutlinedButton(
                text = "Cancel",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateMillis,
            selectableDates = object : SelectableDates {
                // You can't lose or find something in the future.
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= DateUtils.todayUtcMillis()
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = SpartanRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    val postedId = savedItemId
    if (postedId != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(FoundGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            },
            title = {
                Text(
                    text = if (isEditing) "Report updated!" else "Your item has been posted!",
                    color = FoundGreen,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isEditing) {
                        "Your changes are saved."
                    } else {
                        "It will now appear in Home."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { onViewItem(postedId) }) {
                    Text("View Item", color = SpartanRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) {
                    Text(if (isEditing) "Close" else "Back to Home", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}