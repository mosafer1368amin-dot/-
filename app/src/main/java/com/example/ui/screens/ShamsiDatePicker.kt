package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.JalaliDate
import com.example.ui.ShamsiCalendar
import com.example.ui.toPersianDigits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShamsiDatePickerDialog(
    initialDateStr: String,
    onDateSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val today = remember { ShamsiCalendar.today() }
    val parsedDate = remember(initialDateStr) {
        ShamsiCalendar.parse(initialDateStr) ?: today
    }

    var selectedYear by remember { mutableStateOf(parsedDate.year) }
    var selectedMonth by remember { mutableStateOf(parsedDate.month) }
    var selectedDay by remember { mutableStateOf(parsedDate.day) }

    var viewYear by remember { mutableStateOf(parsedDate.year) }
    var viewMonth by remember { mutableStateOf(parsedDate.month) }

    var showYearPicker by remember { mutableStateOf(false) }

    val selectedJalaliDate = remember(selectedYear, selectedMonth, selectedDay) {
        JalaliDate(selectedYear, selectedMonth, selectedDay)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                // Header displaying selected date info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "انتخاب تاریخ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selectedJalaliDate.toFriendlyString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("selected_shamsi_date_display")
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                // Month / Year Navigation row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous Month (Goes right in RTL layout, left in logical terms. Let's make it intuitive)
                    IconButton(
                        onClick = {
                            if (viewMonth == 1) {
                                viewMonth = 12
                                viewYear--
                            } else {
                                viewMonth--
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward, // Right arrow increases in standard, let's use navigation icons
                            contentDescription = "ماه قبل"
                        )
                    }

                    // Clickable Month & Year label
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showYearPicker = !showYearPicker }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${ShamsiCalendar.monthNames[viewMonth - 1]} ${viewYear.toString().toPersianDigits()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = if (showYearPicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "تغییر سال",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Next Month
                    IconButton(
                        onClick = {
                            if (viewMonth == 12) {
                                viewMonth = 1
                                viewYear++
                            } else {
                                viewMonth++
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, // Left arrow
                            contentDescription = "ماه بعد"
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(260.dp)
                ) {
                    if (showYearPicker) {
                        // Year list selection mode
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            val startYear = today.year - 15
                            val endYear = today.year + 15
                            items(endYear - startYear + 1) { index ->
                                val year = startYear + index
                                val isSelected = year == viewYear
                                Card(
                                    onClick = {
                                        viewYear = year
                                        showYearPicker = false
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = year.toString().toPersianDigits(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Days grid selection mode
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Weekdays labels
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val weekdays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                                weekdays.forEach { dayLabel ->
                                    Text(
                                        text = dayLabel,
                                        modifier = Modifier.width(36.dp),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Grid of days
                            val daysInMonth = ShamsiCalendar.getDaysInMonth(viewYear, viewMonth)
                            val firstDayOfWeek = ShamsiCalendar.getDayOfWeek(viewYear, viewMonth, 1)

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(7),
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Empty slots for preceding days
                                items(firstDayOfWeek) {
                                    Spacer(modifier = Modifier.size(36.dp))
                                }

                                // Days of month
                                items(daysInMonth) { index ->
                                    val dayNum = index + 1
                                    val isSelected = viewYear == selectedYear && viewMonth == selectedMonth && dayNum == selectedDay
                                    val isToday = viewYear == today.year && viewMonth == today.month && dayNum == today.day

                                    val baseModifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                else -> Color.Transparent
                                            }
                                        )
                                    val dayModifier = if (isToday && !isSelected) {
                                        baseModifier.border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        baseModifier
                                    }

                                    Box(
                                        modifier = dayModifier
                                            .clickable {
                                                selectedYear = viewYear
                                                selectedMonth = viewMonth
                                                selectedDay = dayNum
                                            }
                                            .testTag("day_button_$dayNum"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString().toPersianDigits(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isToday -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            selectedYear = today.year
                            selectedMonth = today.month
                            selectedDay = today.day
                            viewYear = today.year
                            viewMonth = today.month
                            showYearPicker = false
                        }
                    ) {
                        Text("امروز")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismissRequest) {
                            Text("انصراف")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val formatted = ShamsiCalendar.format(selectedJalaliDate)
                                onDateSelected(formatted)
                                onDismissRequest()
                            },
                            modifier = Modifier.testTag("confirm_date_button")
                        ) {
                            Text("تأیید")
                        }
                    }
                }
            }
        }
    }
}
