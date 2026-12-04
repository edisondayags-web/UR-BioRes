package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check

private val BASE_ROLES = listOf(
    "Engineer", "Doctor", "Nurse", "Driver", "Laborer", "Welder",
    "Cashier", "Helper", "Teacher", "Security Guard", "Electrician",
    "Software Developer", "Ads Manager", "Cook"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TargetPicker(
    ageRange: ClosedFloatingPointRange<Float>,
    onAgeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    roles: Set<String>,
    onRolesChange: (Set<String>) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var otherOpen by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf("") }
    val blue = Color(0xFF1E5BFF)

    val all = BASE_ROLES + roles.filter { r -> BASE_ROLES.none { it.equals(r, true) } }
    val shown = all.filter { it.contains(query.trim(), true) }

    fun toggle(r: String) {
        onRolesChange(if (roles.contains(r)) roles - r else roles + r)
    }

    Column(Modifier.fillMaxWidth()) {
        Text("Select Target", color = Color.White, fontSize = 20.sp)
        Text("Refine who will see your post", color = Color(0xFFB8C4F0), fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Age range", color = Color(0xFFB8C4F0))
            Text("${ageRange.start.toInt()} - ${ageRange.endInclusive.toInt()}", color = Color.White)
        }
        RangeSlider(
            value = ageRange,
            onValueChange = { onAgeChange(it) },
            valueRange = 18f..65f,
            steps = 46
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Search who to reach...") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            shown.forEach { r ->
                val sel = roles.contains(r)
                FilterChip(
                    selected = sel,
                    onClick = { toggle(r) },
                    label = { Text(r) },
                    leadingIcon = if (sel) {
                        { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = Color(0xFFB8C4F0),
                        selectedContainerColor = blue,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
            FilterChip(
                selected = otherOpen,
                onClick = { otherOpen = !otherOpen },
                label = { Text("Other") },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    labelColor = Color(0xFFB8C4F0),
                    selectedContainerColor = blue,
                    selectedLabelColor = Color.White
                )
            )
        }

        if (otherOpen) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = custom,
                    onValueChange = { if (it.length <= 30) custom = it },
                    singleLine = true,
                    placeholder = { Text("Type your target (e.g. Welder, Coder)") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = custom.isNotBlank() && roles.size < 10,
                    onClick = {
                        val v = custom.trim().replaceFirstChar { it.uppercase() }
                        if (all.none { it.equals(v, true) }) onRolesChange(roles + v)
                        else if (!roles.contains(v)) onRolesChange(roles + v)
                        custom = ""
                    }
                ) { Text("Add") }
            }
        }
    }
}
