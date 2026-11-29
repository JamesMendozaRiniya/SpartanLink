
package com.example.spartanlink.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.components.ConnectionBanner
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.ScreenHeader
import com.example.spartanlink.ui.components.SpartanButton
import com.example.spartanlink.ui.components.SpartanOutlinedButton
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.ui.components.rememberMessageHost
import com.example.spartanlink.util.DateUtils
import com.example.spartanlink.util.ImageUtils
import kotlinx.coroutines.launch

private const val MAX_NAME_LENGTH = 60
private const val MAX_DESCRIPTION_LENGTH = 500
private const val MAX_LOCATION_LENGTH = 80

@OptIn(ExperimentalMaterial3Api::class)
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
    val colors = MaterialTheme.colorScheme

    var itemType by rememberSaveable {
        mutableStateOf(initialItem?.itemType ?: Item.LOST)
    }

    var itemName by rememberSaveable {
        mutableStateOf(initialItem?.itemName.orEmpty())
    }

    var description by rememberSaveable {
        mutableStateOf(initialItem?.description.orEmpty())
    }

    var category by rememberSaveable {
        mutableStateOf(initialItem?.category.orEmpty())
    }

    var location by rememberSaveable {
        mutableStateOf(initialItem?.location.orEmpty())
    }

    var dateMillis by rememberSaveable {
        mutableLongStateOf(
            initialItem?.dateReported?.takeIf { it > 0L }
                ?: DateUtils.todayUtcMillis()
        )
    }

    var photoBase64 by remember {
        mutableStateOf(initialItem?.photoBase64)
    }

    var isProcessingPhoto by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var savedItemId by remember {
        mutableStateOf<String?>(null)
    }

    val snackbarHostState =
        rememberMessageHost(snackbarMessage, onSnackbarShown)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true

                val encoded = ImageUtils.uriToBase64(context, uri)

                if (encoded != null) {
                    performAppHaptic(context)
                    photoBase64 = encoded
                    errorMessage = null
                } else {
                    errorMessage =
                        "Couldn't use that photo. Please try a different one."
                }

                isProcessingPhoto = false
            }
        }
    }

    SpartanScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {

                ScreenHeader(
                    title = if (isEditing) "Edit Report" else "Report an Item",
                    subtitle = if (isEditing) {
                        "Update the details of your report"
                    } else {
                        "Help reunite lost items with their owners"
                    },
                    onBack = if (isEditing) {
                        {
                            performAppHaptic(context)
                            onBack()
                        }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp)
                )

                ConnectionBanner()

                Spacer(Modifier.height(10.dp))

                SectionLabel("What would you like to report?")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TypeOption(
                        title = "I lost something",
                        selected = itemType == Item.LOST,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            performAppHaptic(context)
                            itemType = Item.LOST
                            errorMessage = null
                        }
                    )

                    TypeOption(
                        title = "I found something",
                        selected = itemType == Item.FOUND,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            performAppHaptic(context)
                            itemType = Item.FOUND
                            errorMessage = null
                        }
                    )
                }

                Spacer(Modifier.height(22.dp))

                SectionLabel("Item Photo")

                Text(
                    text = "Adding a photo can make the item easier to identify.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surfaceVariant)
                        .clickable(enabled = !isProcessingPhoto) {
                            performAppHaptic(context)
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isProcessingPhoto -> {
                            CircularProgressIndicator(
                                color = colors.primary
                            )
                        }

                        photoBase64 != null -> {
                            ItemPhoto(
                                base64 = photoBase64,
                                modifier = Modifier.fillMaxSize(),
                                requestedSize = 800
                            )

                            Surface(
                                onClick = {
                                    performAppHaptic(context)
                                    photoBase64 = null
                                },
                                shape = CircleShape,
                                color = colors.surface,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove photo",
                                        tint = colors.onSurface
                                    )
                                }
                            }
                        }

                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(colors.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    text = "Add an item photo",
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface
                                )

                                Text(
                                    text = "Tap to choose a photo (optional)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                SectionLabel("Item Name")

                StyledItemField(
                    value = itemName,
                    onValueChange = {
                        itemName = it.take(MAX_NAME_LENGTH)
                        errorMessage = null
                    },
                    placeholder = "e.g. Black wallet"
                )

                Spacer(Modifier.height(18.dp))

                SectionLabel("Description")

                StyledItemField(
                    value = description,
                    onValueChange = {
                        description = it.take(MAX_DESCRIPTION_LENGTH)
                        errorMessage = null
                    },
                    placeholder = if (itemType == Item.FOUND) {
                        "Describe the item without revealing details only its owner would know"
                    } else {
                        "Include its color, brand, appearance, or distinguishing marks"
                    },
                    minLines = 4,
                    maxLines = 6
                )

                Text(
                    text = "${description.length}/$MAX_DESCRIPTION_LENGTH",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )

                Spacer(Modifier.height(20.dp))

                SectionLabel("Category")

                Text(
                    text = if (category.isBlank()) {
                        "Choose a category. Tap it again to clear your selection."
                    } else {
                        "Selected: $category. Tap it again to deselect."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Item.CATEGORIES.chunked(3).forEach { categoryRow ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categoryRow.forEach { option ->
                            CategoryOption(
                                title = option,
                                selected = category == option,
                                icon = categoryIcon(option),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    performAppHaptic(context)

                                    category = if (category == option) {
                                        ""
                                    } else {
                                        option
                                    }

                                    errorMessage = null
                                }
                            )
                        }

                        repeat(3 - categoryRow.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                SectionLabel(
                    if (itemType == Item.FOUND) {
                        "Where was it found?"
                    } else {
                        "Where was it lost?"
                    }
                )

                StyledItemField(
                    value = location,
                    onValueChange = {
                        location = it.take(MAX_LOCATION_LENGTH)
                        errorMessage = null
                    },
                    placeholder = "e.g. Library, CICS Building"
                )

                Spacer(Modifier.height(18.dp))

                SectionLabel(
                    if (itemType == Item.FOUND) {
                        "Date Found"
                    } else {
                        "Date Lost"
                    }
                )

                Box {
                    OutlinedTextField(
                        value = DateUtils.formatDate(dateMillis),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Choose date",
                                tint = colors.primary
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = itemFieldColors()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                performAppHaptic(context)
                                showDatePicker = true
                            }
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (errorMessage != null) {
                    Surface(
                        color = colors.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = colors.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                }

                SpartanButton(
                    text = if (isEditing) "Save Changes" else "Post Item",
                    enabled = !isProcessingPhoto && savedItemId == null,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        when {
                            itemName.isBlank() -> {
                                errorMessage = "Please enter the item name."
                            }

                            description.isBlank() -> {
                                errorMessage = "Please add a short description."
                            }

                            category.isBlank() -> {
                                errorMessage = "Please choose a category."
                            }

                            location.isBlank() -> {
                                errorMessage = "Please enter the location."
                            }

                            userId.isBlank() -> {
                                errorMessage = "You must be logged in to post an item."
                            }

                            else -> {
                                val base = initialItem ?: Item()

                                val item = base.copy(
                                    userId = if (isEditing) base.userId else userId,
                                    userName = if (isEditing) {
                                        base.userName
                                    } else {
                                        userName.ifBlank { "Student" }
                                    },
                                    itemName = itemName.trim(),
                                    description = description.trim(),
                                    category = category,
                                    location = location.trim(),
                                    dateReported = dateMillis,
                                    photoBase64 = photoBase64,
                                    itemType = itemType
                                )

                                val resultId = onSubmit(item)

                                if (resultId.isNotBlank()) {
                                    performAppHaptic(context)
                                    savedItemId = resultId
                                } else {
                                    savedItemId = null
                                }
                            }
                        }
                    }
                )

                Spacer(Modifier.height(10.dp))

                SpartanOutlinedButton(
                    text = "Cancel",
                    onClick = {
                        performAppHaptic(context)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(
                    utcTimeMillis: Long
                ): Boolean {
                    return utcTimeMillis <= DateUtils.todayUtcMillis()
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        performAppHaptic(context)

                        pickerState.selectedDateMillis?.let {
                            dateMillis = it
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "OK",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = colors.onSurface
                    )
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = colors.surface
            )
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = colors.surface,
                    titleContentColor = colors.onSurface,
                    headlineContentColor = colors.onSurface,
                    weekdayContentColor = colors.onSurfaceVariant,
                    subheadContentColor = colors.onSurfaceVariant,
                    yearContentColor = colors.onSurface,
                    currentYearContentColor = colors.primary,
                    selectedYearContentColor = colors.onPrimary,
                    selectedYearContainerColor = colors.primary,
                    dayContentColor = colors.onSurface,
                    disabledDayContentColor = colors.onSurface.copy(
                        alpha = 0.35f
                    ),
                    selectedDayContentColor = colors.onPrimary,
                    selectedDayContainerColor = colors.primary,
                    todayContentColor = colors.primary,
                    todayDateBorderColor = colors.primary
                )
            )
        }
    }

    val postedId = savedItemId

    if (postedId != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = colors.surface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            color = colors.tertiaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = colors.tertiary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            },
            title = {
                Text(
                    text = if (isEditing) "Report updated!" else "Item posted!",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isEditing) {
                        "Your changes have been saved."
                    } else {
                        "Your item will now appear on the Home page."
                    },
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        performAppHaptic(context)
                        onViewItem(postedId)
                    }
                ) {
                    Text(
                        text = "View Item",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        performAppHaptic(context)
                        onBack()
                    }
                ) {
                    Text(
                        text = if (isEditing) "Close" else "Back to Home",
                        color = colors.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun StyledItemField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = minLines == 1,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(14.dp),
        colors = itemFieldColors()
    )
}

@Composable
private fun itemFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
)

@Composable
private fun TypeOption(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            colors.primaryContainer
        } else {
            colors.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 16.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(6.dp))
            }

            Text(
                text = title,
                color = if (selected) {
                    colors.onPrimaryContainer
                } else {
                    colors.onSurface
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                }
            )
        }
    }
}

@Composable
private fun CategoryOption(
    title: String,
    selected: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val animatedContainerColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primaryContainer
        } else {
            colors.surfaceVariant
        },
        animationSpec = tween(
            durationMillis = 220,
            easing = FastOutSlowInEasing
        ),
        label = "categoryContainerColor"
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primary
        } else {
            colors.outline
        },
        animationSpec = tween(
            durationMillis = 220,
            easing = FastOutSlowInEasing
        ),
        label = "categoryBorderColor"
    )

    val animatedIconTint by animateColorAsState(
        targetValue = if (selected) {
            colors.onPrimaryContainer
        } else {
            colors.onSurface
        },
        animationSpec = tween(
            durationMillis = 220,
            easing = FastOutSlowInEasing
        ),
        label = "categoryIconTint"
    )

    val animatedTextColor by animateColorAsState(
        targetValue = if (selected) {
            colors.onPrimaryContainer
        } else {
            colors.onSurface
        },
        animationSpec = tween(
            durationMillis = 220,
            easing = FastOutSlowInEasing
        ),
        label = "categoryTextColor"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 94.dp),
        shape = RoundedCornerShape(16.dp),
        color = animatedContainerColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = animatedBorderColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 5.dp,
                    vertical = 11.dp
                )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                colors.primary.copy(alpha = 0.20f)
                            } else {
                                colors.surface
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = animatedIconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = animatedTextColor,
                    fontWeight = if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    maxLines = 2
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                )
            }
        }
    }
}

private fun categoryIcon(category: String): ImageVector {
    val value = category.lowercase()

    return when {
        "electronic" in value ||
                "gadget" in value ||
                "device" in value -> Icons.Default.Devices

        "phone" in value ||
                "mobile" in value -> Icons.Default.PhoneAndroid

        "book" in value ||
                "notebook" in value ||
                "document" in value -> Icons.Default.MenuBook

        "bag" in value ||
                "backpack" in value -> Icons.Default.Backpack

        "key" in value -> Icons.Default.Key

        "card" in value ||
                "wallet" in value -> Icons.Default.CreditCard

        "watch" in value ||
                "jewel" in value ||
                "accessor" in value -> Icons.Default.Watch

        "headphone" in value ||
                "audio" in value -> Icons.Default.Headphones

        "school" in value ||
                "uniform" in value -> Icons.Default.School

        "clothing" in value ||
                "apparel" in value -> Icons.Default.Work

        else -> Icons.Default.Category
    }
}
