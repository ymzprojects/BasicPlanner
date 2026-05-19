package com.ymz.basicplanner.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ymz.basicplanner.data.AppStateStore

import com.ymz.basicplanner.model.*
import com.ymz.basicplanner.model.TimedSessionEntity

import com.ymz.basicplanner.ui.AccentGreen
import com.ymz.basicplanner.ui.AccentOrange
import com.ymz.basicplanner.ui.AccentRed
import com.ymz.basicplanner.ui.DarkSurface
import com.ymz.basicplanner.ui.DarkSurfaceAlt
import com.ymz.basicplanner.ui.TextMuted
import com.ymz.basicplanner.ui.TextPrimary
import kotlinx.coroutines.launch
import java.time.LocalTime
import com.ymz.basicplanner.R
import com.ymz.basicplanner.model.getLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockTimePickerDialog(
    onDismiss: () -> Unit, onConfirmTime: (LocalTime) -> Unit
) {
    val strSelectTime = stringResource(id = R.string.dialog_select_time)
    val strOk = stringResource(id = R.string.dialog_ok)
    val strCancel = stringResource(id = R.string.dialog_cancel)

    val state = rememberTimePickerState()
    AlertDialog(onDismissRequest = onDismiss, title = { Text(strSelectTime) }, text = {
        TimePicker(
            state = state
        )
    }, confirmButton = {
        TextButton(
            onClick = {
                onConfirmTime(
                    LocalTime.of(state.hour, state.minute)
                )
                onDismiss()
            }) { Text(strOk) }
    }, dismissButton = {
        TextButton(onClick = onDismiss) { Text(strCancel) }
    })
}

@Composable
fun UniversalEntityInfoDialog(
    entity: BaseEntity,
    kind: EntityKind,
    title: String,
    creationState: CreationState,
    onDismiss: () -> Unit,
    dailyRms: Map<Long, Int> = emptyMap(),
    showRmInfo: Boolean = false,
    ongoingSessions: List<SessionEntity> = emptyList(),
    onResumeSession: (Long) -> Unit = {},
    onDeleteSession: (Long) -> Unit = {},
    onEditRequest: ((BaseEntity) -> Unit)? = null,
    actionContent: @Composable (BaseEntity, EntityKind, Color) -> Unit = { _, _, _ -> }
) {
    val strClose = stringResource(id = R.string.dialog_close)
    val strStructure = stringResource(id = R.string.dialog_structure)
    val strOngoingSessions = stringResource(id = R.string.dialog_ongoing_sessions)
    val strUnknown = stringResource(id = R.string.unknown)
    val strRestDay = stringResource(id = R.string.rest_day_name)


    var ongoingExpanded by remember { mutableStateOf(false) }

    val displayName = entity.getFormatName(creationState.movements, strUnknown = strUnknown, strRestDay = strRestDay)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceAlt,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strClose, color = AccentOrange) }
        },
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontSize = 24.sp
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {

                if (kind != EntityKind.MOVEMENT) {

                Text(
                    text = strStructure,
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Box(modifier = Modifier.heightIn(max = 280.dp)) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        item {
                            EntityTreeItem(
                                entity = entity,
                                kind = kind,
                                creationState = creationState,
                                isRoot = true,
                                dailyRms = dailyRms,
                                showRmInfo = showRmInfo,
                                onEdit = onEditRequest,
                                actionContent = actionContent
                            )
                        }
                    }
                }
                if (ongoingSessions.isNotEmpty()) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { ongoingExpanded = !ongoingExpanded }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (ongoingExpanded) Icons.Default.ExpandMore else Icons.AutoMirrored.Filled.ArrowRight,
                            contentDescription = null, tint = AccentGreen
                        )
                        Text(
                            text = strOngoingSessions,
                            color = AccentGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (ongoingExpanded) {
                        Box(modifier = Modifier.heightIn(max = 140.dp)) {
                            LazyColumn {
                                items(ongoingSessions) { session ->
                                    OngoingSessionRow(session, onResumeSession, onDeleteSession)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
            }
        }
    )
}

@Composable
fun EntityEditDialog(
    kind: EntityKind,
    availableChildren: List<BaseEntity>,
    initialEntity: BaseEntity?,
    initialChildren: List<BaseEntity>,
    initialExerciseEntries: List<SetEntry>,
    creationState: CreationState,
    onDismiss: () -> Unit,
    onConfirm: (name: String, orderedChildIds: List<Long>, entries: List<SetEntry>) -> Unit
) {

    val strCancel = stringResource(id = R.string.dialog_cancel)
    val strOk = stringResource(id = R.string.dialog_ok)
    val strCreate = stringResource(id = R.string.dialog_create)
    val strEdit = stringResource(id = R.string.dialog_edit)
    val strMovement = stringResource(id = R.string.dialog_movement)
    val strSelect = stringResource(id = R.string.dialog_select)
    val strSelectPlaceholder = stringResource(id = R.string.dialog_select_placeholder)
    val strVariant = stringResource(id = R.string.dialog_variant)
    val strName = stringResource(id = R.string.dialog_name)
    val strComposition = stringResource(id = R.string.dialog_composition)
    val strEmpty = stringResource(id = R.string.dialog_composition_empty)
    val strSet = stringResource(id = R.string.dialog_set)
    val strRep = stringResource(id = R.string.dialog_rep)
    val strIntensityPercent = stringResource(id = R.string.dialog_intensity_percent)
    val strRestSec = stringResource(id = R.string.dialog_rest_sec)
    var name by remember { mutableStateOf(initialEntity?.name ?: "") }
    val strUnknown = stringResource(id = R.string.dialog_unknown)
    val strRestDay = stringResource(id = R.string.rest_day_name)
    val daysPrefixes = listOf(
        stringResource(id = R.string.dialog_day_prefix_mon),
        stringResource(id = R.string.dialog_day_prefix_tue),
        stringResource(id = R.string.dialog_day_prefix_wed),
        stringResource(id = R.string.dialog_day_prefix_thu),
        stringResource(id = R.string.dialog_day_prefix_fri),
        stringResource(id = R.string.dialog_day_prefix_sat),
        stringResource(id = R.string.dialog_day_prefix_sun)
    )
    val strDeleteLast = stringResource(id = R.string.dialog_delete_last)
    val strAddEntry = stringResource(id = R.string.dialog_add_entry)
    val strAvailableElements = stringResource(id = R.string.dialog_available_elements)
    val strWeekLimitReached = stringResource(id = R.string.dialog_week_limit_reached)
    val strLabel = kind.getLabel()

    val selectedChildIds = remember {
        mutableStateListOf<Long>().apply {
            if (kind == EntityKind.EXERCISE && initialEntity is ExerciseEntity) {
                add(initialEntity.movementId)
            } else if (kind != EntityKind.DAY) {
                addAll(initialChildren.map { it.id })
            }
        }
    }
    val tempSlots = remember { mutableStateListOf<TempSlot>().apply {
        if (kind == EntityKind.DAY) {
            initialChildren.forEach { child ->
                val ts = child as TimedSessionEntity
                creationState.sessions.find { it.id == ts.sessionId }?.let { add(TempSlot(ts.time, it)) }
            }
        }
    } }
    val exerciseEntries = remember { mutableStateListOf<SetEntry>().apply {
        if (kind == EntityKind.EXERCISE) {
            addAll(initialExerciseEntries)
        }
    } }
    val childrenListState = rememberLazyListState()
    var timePickerForSession by remember { mutableStateOf<SessionEntity?>(null) }
    var timePickerEditIndex by remember { mutableStateOf<Int?>(null) }
    if (timePickerForSession != null) {
        ClockTimePickerDialog(
            onDismiss = { timePickerForSession = null },
            onConfirmTime = { selectedTime ->
                val s = timePickerForSession!!
                if (timePickerEditIndex == null) {
                    val slot = TempSlot(selectedTime, s)
                    val idx = tempSlots.indexOfFirst { it.time > selectedTime }
                    if (idx == -1) tempSlots.add(slot) else tempSlots.add(idx, slot)
                } else {
                    val oldIndex = timePickerEditIndex!!
                    val updated = tempSlots[oldIndex].copy(time = selectedTime)
                    tempSlots.removeAt(oldIndex)
                    val insertIndex = tempSlots.indexOfFirst { it.time > selectedTime }
                    if (insertIndex == -1) tempSlots.add(updated) else tempSlots.add(insertIndex, updated)
                }
                timePickerForSession = null
            }
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceAlt,
        dismissButton = { TextButton(onClick = onDismiss) { Text(strCancel, color = TextMuted) } },
        
        confirmButton = {
            TextButton(onClick = {
                val finalName = if (kind == EntityKind.EXERCISE) name else name.ifBlank { strLabel }
                if (kind == EntityKind.DAY) {
                    val ids = tempSlots.map { slot ->
                        val id = creationState.newId()
                        creationState.timedSessions += TimedSessionEntity(id, slot.session.name, "", slot.time, slot.session.id)
                        id
                    }
                    onConfirm(finalName, ids, emptyList())
                } else {
                    onConfirm(finalName, selectedChildIds.toList(), exerciseEntries.toList())
                }
            }) { Text(strOk, color = AccentOrange, fontWeight = FontWeight.Bold) }
        },
        title = { Text(if (initialEntity == null) strCreate else strEdit, color = TextPrimary) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {


                if (kind == EntityKind.EXERCISE)
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(modifier = Modifier.weight(0.7f)) {
                            var expanded by remember { mutableStateOf(false) }
                            val selectedId = selectedChildIds.firstOrNull()
                            val selectedMovement = availableChildren.find { it.id == selectedId }

                            OutlinedTextField(
                                value = selectedMovement?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strMovement) },
                                placeholder = { Text(strSelectPlaceholder, color = TextMuted) },
                                singleLine = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.UnfoldMore,
                                        contentDescription = strSelect,

                                        tint = if (expanded) AccentOrange else TextMuted
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                colors = OutlinedTextFieldDefaults.colors(

                                    unfocusedBorderColor = if (expanded) AccentOrange else TextMuted,
                                    focusedBorderColor = AccentOrange,


                                    unfocusedLabelColor = if (expanded) AccentOrange else TextMuted,
                                    focusedLabelColor = AccentOrange,

                                    cursorColor = AccentOrange,
                                    disabledTextColor = TextPrimary,
                                    disabledBorderColor = if (expanded) AccentOrange else TextMuted,
                                    disabledPlaceholderColor = TextMuted,
                                    disabledLabelColor = TextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )


                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { expanded = true }
                            )


                            UnifiedSelectionMenu(
                                expanded = expanded,
                                onDismiss = { expanded = false },
                                modifier = Modifier.heightIn(max = 280.dp),
                                items = availableChildren,
                                itemLabel = { it.name },
                                selectedItem = selectedMovement,
                                onItemClick = { movement ->
                                    selectedChildIds.clear()
                                    selectedChildIds.add(movement.id)
                                    expanded = false
                                }
                            )
                        }

                        
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(strVariant, fontSize = 10.sp) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = TextMuted, focusedBorderColor = AccentOrange,
                                unfocusedLabelColor = TextMuted, focusedLabelColor = AccentOrange,
                                cursorColor = AccentOrange
                            ),
                            modifier = Modifier.weight(0.3f)
                        )
                    }

                }
                else
                {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strName) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = TextMuted, focusedBorderColor = AccentOrange,
                            unfocusedLabelColor = TextMuted, focusedLabelColor = AccentOrange,
                            cursorColor = AccentOrange
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (kind != EntityKind.MOVEMENT) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    strComposition,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val isEmpty = when (kind) {
                    EntityKind.EXERCISE -> exerciseEntries.isEmpty()
                    EntityKind.DAY -> tempSlots.isEmpty()
                    else -> selectedChildIds.isEmpty()
                }
                if (isEmpty) {
                    Text(strEmpty, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else
                {
                    if (kind == EntityKind.EXERCISE) {
                        DraggableReorderableList(
                            items = exerciseEntries,
                            listState = childrenListState,
                            onRemove = null,
                        ) { index, entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp), 
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NumberInputField(
                                    entry.sets.toString(),
                                    { v ->
                                        exerciseEntries[index] =
                                            entry.copy(sets = v.toIntOrNull() ?: 0)
                                    },
                                    strSet,
                                    Modifier.weight(1f)
                                )
                                NumberInputField(
                                    entry.reps.toString(),
                                    { v ->
                                        exerciseEntries[index] =
                                            entry.copy(reps = v.toIntOrNull() ?: 0)
                                    },
                                    strRep,
                                    Modifier.weight(1f)
                                )
                                NumberInputField(
                                    entry.intensity.toString(),
                                    { v ->
                                        exerciseEntries[index] =
                                            entry.copy(intensity = v.toIntOrNull() ?: 0)
                                    },
                                    strIntensityPercent,
                                    Modifier.weight(1f)
                                )
                                NumberInputField(
                                    entry.rest.toString(),
                                    { v ->
                                        exerciseEntries[index] =
                                            entry.copy(rest = v.toIntOrNull() ?: 0)
                                    },
                                    strRestSec,
                                    Modifier.weight(1.1f)
                                )
                            }
                        }
                    } 
                    else if (kind == EntityKind.DAY) {
                        DraggableReorderableList(
                            items = tempSlots,
                            listState = childrenListState,
                            onRemove = { tempSlots.removeAt(it) },
                            
                            customSwapLogic = { from, to ->
                                val sessionFrom = tempSlots[from].session
                                val sessionTo = tempSlots[to].session
                                tempSlots[from] = tempSlots[from].copy(session = sessionTo)
                                tempSlots[to] = tempSlots[to].copy(session = sessionFrom)
                            },
                            
                            onItemClick = { i, _ ->
                                timePickerEditIndex = i
                                timePickerForSession = tempSlots[i].session
                            }
                        ) { _, slot ->
                            Text("${slot.time}",
                                color = AccentOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(60.dp))
                            Text(slot.session.name, color = TextPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                    else if (kind == EntityKind.SESSION) {
                        DraggableReorderableList(
                            items = selectedChildIds,
                            listState = childrenListState,
                            onRemove = { selectedChildIds.removeAt(it) }
                        ) { index, id ->
                            
                            val exercise = availableChildren.find { it.id == id } as? ExerciseEntity
                            val displayName = exercise?.getFormatName(creationState.movements, strUnknown=strUnknown, strRestDay=strRestDay)
                                ?: androidx.compose.ui.text.AnnotatedString(strUnknown)

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    color = AccentOrange,
                                    fontWeight = FontWeight.Bold
                                )
                                
                                Text(
                                    text = displayName,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    else {
                        DraggableReorderableList(
                            items = selectedChildIds, listState = childrenListState,
                            onRemove = { selectedChildIds.removeAt(it) }
                        ) { index, id ->
                            val cName = if (id == CreationState.REST_DAY_ID) {
                                stringResource(id = R.string.rest_day_name)
                            } else {
                                when (kind) {
                                    EntityKind.WEEK -> (creationState.days.find { it.id == id } ?: creationState.sessions.find { it.id == id })?.name
                                    EntityKind.PROGRAM -> (creationState.blocks.find { it.id == id } ?: creationState.weeks.find { it.id == id })?.name
                                    EntityKind.BLOCK -> creationState.weeks.find { it.id == id }?.name
                                    else -> availableChildren.find { it.id == id }?.name
                                } ?: strUnknown
                            }
                            
                            val prefix = if (kind == EntityKind.WEEK) {
                                (daysPrefixes.getOrNull(index) ?: "")
                            } else {
                                "${index + 1}."
                            }
                            
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = prefix,
                                    color = AccentOrange,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cName,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                if (kind == EntityKind.EXERCISE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (exerciseEntries.isNotEmpty()) {
                            TextButton(onClick = { exerciseEntries.removeAt(exerciseEntries.lastIndex) }) {
                                Icon(
                                    Icons.Default.Close,
                                    null,
                                    tint = AccentRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strDeleteLast, color = AccentRed)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        TextButton(onClick = {
                            val entryToAdd = when (exerciseEntries.size) {
                                0 -> {
                                    
                                    SetEntry(creationState.newId(), 0, 0, 0, 0)
                                }
                                1 -> {
                                    
                                    exerciseEntries.last().copy(id = creationState.newId())
                                }
                                else -> {
                                    
                                    val last = exerciseEntries.last()
                                    val secondToLast = exerciseEntries[exerciseEntries.size - 2]
                                    val setsDelta = last.sets - secondToLast.sets
                                    val repsDelta = last.reps - secondToLast.reps
                                    val intensityDelta = last.intensity - secondToLast.intensity
                                    val restDelta = last.rest - secondToLast.rest
                                    
                                    val newSets = (last.sets + setsDelta).coerceAtLeast(0)
                                    val newReps = (last.reps + repsDelta).coerceAtLeast(0)
                                    val newIntensity = (last.intensity + intensityDelta).coerceAtLeast(0)
                                    val newRest = (last.rest + restDelta).coerceAtLeast(0)

                                    SetEntry(creationState.newId(), newSets, newReps, newIntensity, newRest)
                                }
                            }
                            exerciseEntries.add(entryToAdd)
                        }) {
                            Icon(
                                Icons.Default.Add,
                                null,
                                tint = AccentOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strAddEntry, color = AccentOrange)
                        }

                    }
                } else {
                    Text(
                        strAvailableElements,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val isWeek = (kind == EntityKind.WEEK)
                    if (isWeek && selectedChildIds.size >= 7) {
                        Text(
                            strWeekLimitReached,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Red
                        )
                    } else if (kind == EntityKind.WEEK || kind == EntityKind.PROGRAM) {
                        val (list1, title1, list2, title2) = if (kind == EntityKind.WEEK) {
                            Triple(
                                availableChildren.filterIsInstance<DayEntity>(),
                                stringResource(R.string.days),
                                availableChildren.filterIsInstance<SessionEntity>()
                            ).let { (days, daysTitle, sessions) ->
                                Quadruple(days, daysTitle, sessions, stringResource(R.string.sessions))
                            }
                        } else { 
                            Triple(
                                availableChildren.filterIsInstance<BlockEntity>(),
                                stringResource(R.string.blocks),
                                availableChildren.filterIsInstance<WeekEntity>()
                            ).let { (blocks, blocksTitle, weeks) ->
                                Quadruple(blocks, blocksTitle, weeks, stringResource(R.string.weeks))
                            }
                        }

                        Column {
                            Text(title1, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                if (isWeek) {
                                    item {
                                        AssistChip(
                                            onClick = { selectedChildIds.add(CreationState.REST_DAY_ID) },
                                            label = { Text(stringResource(id = R.string.rest_day_name), color = Color.Black) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = AssistChipDefaults.assistChipColors(containerColor = Color.White, labelColor = Color.Black),
                                            border = BorderStroke(1.dp, Color.White)
                                        )
                                    }
                                }
                                items(list1) { child ->
                                    Chip(child) { selectedChildIds.add(it) }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(title2, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                items(list2) { child ->
                                    Chip(child) { selectedChildIds.add(it) }
                                }
                            }
                        }
                    }
                    else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            
                            if (isWeek) {
                                item {
                                    AssistChip(
                                        onClick = { selectedChildIds.add(CreationState.REST_DAY_ID) },
                                        label = {
                                            Text(
                                                stringResource(id = R.string.rest_day_name),
                                                color = Color.Black
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = Color.White,
                                            labelColor = Color.Black
                                        ),
                                        border = BorderStroke(1.dp, Color.White)
                                    )
                                }
                            }
                            itemsIndexed(availableChildren) { _, child ->
                                AssistChip(
                                    onClick = {
                                        if (kind == EntityKind.DAY) timePickerForSession =
                                            child as SessionEntity else selectedChildIds.add(child.id)
                                    },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        )
                                        {
                                            if (child is ExerciseEntity) {
                                            
                                            val mName = creationState.movements.find { it.id == child.movementId }?.name ?: strUnknown
                                            Text(truncate(mName))

                                            if (child.name.isNotBlank()) {
                                                Text(
                                                    text = truncate(child.name),
                                                    color = AccentOrange,
                                                    maxLines = 1
                                                )
                                            }
                                        } else {
                                            Text(truncate(child.name))
                                        }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = DarkSurface,
                                        labelColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, AccentOrange)
                                )
                            }
                        }
                    }
                }
            }}
        }
    )
}

@Composable
private fun Chip(child: BaseEntity, onClick: (Long) -> Unit) {
    AssistChip(
        onClick = { onClick(child.id) },
        label = { Text(truncate(child.name)) },
        shape = RoundedCornerShape(14.dp),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = DarkSurface,
            labelColor = Color.White
        ),
        border = BorderStroke(1.dp, AccentOrange)
    )
}

private fun truncate(text: String, maxLength: Int = 15): String {
    return if (text.length > maxLength) "${text.substring(0, maxLength)}..." else text
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)


@Composable
fun AdvancedSettingsDialog(
    creationState: CreationState,
    selectedProgram: ProgramEntity?,
    selectedActiveProgram: ActiveProgram?,
    isExporting: Boolean,
    isSharing: Boolean,
    isExportingCsv: Boolean,
    onDismiss: () -> Unit,
    onChangeName: () -> Unit,
    onImportRequest: () -> Unit,
    onExportBpent: () -> Unit,
    onExportExcel: () -> Unit,
    onExportCsv: () -> Unit,
    onActiveProgramSelected: (ActiveProgram?) -> Unit,
    onDataReset: () -> Unit
) {
    val strTitle = stringResource(id = R.string.settings_title)
    val strChangeUserName = stringResource(id = R.string.settings_change_user_name)
    val strImportProgram = stringResource(id = R.string.settings_import_program)
    val strSharing = stringResource(id = R.string.settings_sharing)
    val strShareProgram = stringResource(id = R.string.settings_share_program)
    val strExporting = stringResource(id = R.string.settings_exporting)
    val strExportToExcel = stringResource(id = R.string.settings_export_to_excel)
    val strGenerateData = stringResource(id = R.string.settings_generate_data)
    val strResetAllData = stringResource(id = R.string.settings_reset_all_data)
    val strClose = stringResource(id = R.string.dialog_close)

    val strExportToCsv = stringResource(id = R.string.settings_export_to_csv)
    val strExportingCsv = stringResource(id = R.string.settings_exporting_csv)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceAlt,
        title = { Text(strTitle, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                SettingsActionRow(strChangeUserName) {
                    onChangeName()
                }
                SettingsActionRow(
                    strImportProgram,
                    onClick = onImportRequest
                )
                if (selectedActiveProgram != null && selectedProgram != null) {
                    SettingsActionRow(
                        label = if (isSharing) strSharing else strShareProgram,
                        enabled = !isSharing,
                        onClick = onExportBpent
                    )
                    SettingsActionRow(
                        label = if (isExporting) strExporting else strExportToExcel,
                        enabled = !isExporting,
                        onClick = onExportExcel
                    )
                    // AJOUTÉ : Le bouton pour l'export CSV
                    SettingsActionRow(
                        label = if (isExportingCsv) strExportingCsv else strExportToCsv,
                        enabled = !isExportingCsv,
                        onClick = onExportCsv
                    )
                }
                SettingsActionRow(strGenerateData) {
                    creationState.populateWithSampleProgram()
                    scope.launch {
                        AppStateStore.save(context, creationState.toAppState())
                    }
                    onDismiss()
                }
                SettingsActionRow(strResetAllData, color = Color.Red) {
                    creationState.reset()
                    onActiveProgramSelected(null)
                    onDataReset()
                    scope.launch {
                        AppStateStore.save(context, creationState.toAppState())
                    }
                    onDismiss()
                }
            }
        },
        confirmButton = {

            TextButton(onClick = onDismiss) { Text(strClose, color = AccentOrange) }
        }
    )
}

@Composable
fun ChangeNameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strTitle = stringResource(id = R.string.change_name_title)
    val strLabel = stringResource(id = R.string.change_name_label)
    val strSave = stringResource(id = R.string.dialog_save)
    val strCancel = stringResource(id = R.string.dialog_cancel)

    var tempName by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceAlt,
        title = { Text(strTitle, color = TextPrimary) },
        text = {
            OutlinedTextField(
                value = tempName,
                onValueChange = { tempName = it },
                label = { Text(strLabel) },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Left,
                    color = TextPrimary
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentOrange,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = AccentOrange,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AccentOrange
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(tempName) }) {
                Text(strSave, color = AccentOrange, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strCancel, color = TextMuted) }
        }
    )
}

@Composable
fun SettingsActionRow(
    label: String,
    color: Color = TextPrimary,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (enabled) color else TextMuted, fontSize = 14.sp)
    }
}

@Composable
fun ValueEditDialog(initialValue: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {

    val strTitle = stringResource(id = R.string.value_dialog_title)
    val strOk = stringResource(id = R.string.dialog_ok)

    var textValue by remember { mutableStateOf(initialValue.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceAlt,
        title = { Text(strTitle, color = TextPrimary) },
        text = {
            OutlinedTextField(
                value = textValue,
                onValueChange = { if (it.all { c -> c.isDigit() }) textValue = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Left,
                    color = TextPrimary
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentOrange,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = AccentOrange,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AccentOrange
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(textValue.toIntOrNull() ?: 0) }) {
                Text(strOk, color = AccentOrange)
            }
        }
    )
}
