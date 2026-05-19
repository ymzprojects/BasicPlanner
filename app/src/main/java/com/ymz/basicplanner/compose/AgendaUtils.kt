package com.ymz.basicplanner.compose

import androidx.compose.ui.geometry.Offset
import com.ymz.basicplanner.model.CreationState
import com.ymz.basicplanner.model.DayEntity
import com.ymz.basicplanner.model.ProgramEntity
import java.time.LocalDate

fun buildProgramCalendar(
    program: ProgramEntity,
    startDate: LocalDate,
    creationState: CreationState
): Map<LocalDate, DayEntity> {
    val daysByDate = mutableMapOf<LocalDate, DayEntity>()
    var currentDate = startDate
    program.blockIds.forEachIndexed { blockIdx, blockId ->
        val block = creationState.blocks.find { it.id == blockId } ?: return@forEachIndexed
        block.weekIds.forEachIndexed { weekIdx, weekId ->
            val week = creationState.weeks.find { it.id == weekId } ?: return@forEachIndexed
            val dayIds = week.dayIds
            val startDayIndex = if (blockIdx == 0 && weekIdx == 0) {
                startDate.dayOfWeek.value - 1
            } else {
                0
            }
            for (i in startDayIndex until 7) {
                val dayId = dayIds.getOrNull(i)
                val dayEntity = if (dayId != null && dayId != CreationState.REST_DAY_ID) {
                    creationState.days.find { it.id == dayId } ?: DayEntity(
                        id = CreationState.REST_DAY_ID,
                        name = "",
                        owner = null
                    )
                } else {
                    DayEntity(
                        id = CreationState.REST_DAY_ID,
                        name = "",
                        owner = null
                    )
                }
                daysByDate[currentDate] = dayEntity
                currentDate = currentDate.plusDays(1)
            }
        }
    }
    return daysByDate
}

fun calculateDateFromGrid(offset: Offset, gridSize: androidx.compose.ui.unit.IntSize, visibleDates: List<LocalDate>): LocalDate? {
    val colWidth = gridSize.width / 7f
    val rowHeight = gridSize.height / 6f
    val col = (offset.x / colWidth).toInt().coerceIn(0, 6)
    val row = (offset.y / rowHeight).toInt().coerceIn(0, 5)
    val index = row * 7 + col
    return visibleDates.getOrNull(index)
}

enum class DayCellMode {
    SEQUENCE,
    AGENDA
}