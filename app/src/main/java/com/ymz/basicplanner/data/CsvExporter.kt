package com.ymz.basicplanner.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.ymz.basicplanner.model.*
import java.io.File
import java.time.LocalDate

object CsvExporter {

    private data class HierarchyInfo(val block: BlockEntity, val week: WeekEntity, val day: DayEntity)

    fun exportItemsToCsv(context: Context, state: CreationState, activeProgram: ActiveProgram) {
        val program = state.programs.find { it.id == activeProgram.programId } ?: return

        
        
        val dateToHierarchyMap = mutableMapOf<LocalDate, HierarchyInfo>()
        var currentDate = activeProgram.startDate
        program.blockIds.forEach { blockId ->
            val block = state.blocks.find { it.id == blockId }
            block?.weekIds?.forEach { weekId ->
                val week = state.weeks.find { it.id == weekId }
                
                
                for (i in 0 until 7) {
                    val dateForThisDay = currentDate.plusDays(i.toLong())
                    val dayOfWeekIndex = dateForThisDay.dayOfWeek.value - 1 

                    
                    val dayId = week?.dayIds?.getOrNull(dayOfWeekIndex)
                    val day = dayId?.let { state.days.find { d -> d.id == it } }
                                
                                ?: DayEntity(id = CreationState.REST_DAY_ID, name = "Rest Day")

                    if (week != null) {
                        dateToHierarchyMap[dateForThisDay] = HierarchyInfo(block, week, day)
                    }
                }
                
                currentDate = currentDate.plusWeeks(1)
            }
        }

        
        val relevantItemFamilies = state.itemFamilies
            .filter { it.itemType != ItemType.VIDEO && it.itemType != ItemType.IMAGE }
            .sortedBy { it.id }

        val headers = listOf("date", "type", "block", "week", "day", "session", "exercise", "entry") + relevantItemFamilies.map { it.name }

        val csvBuilder = StringBuilder()
        csvBuilder.append(headers.joinToString(",")).append("\n")

        
        val sessionInstances = activeProgram.sessionIds.mapNotNull { sessId ->
            state.sessions.find { it.id == sessId }
        }.sortedBy { it.date }

        for (sessionInstance in sessionInstances) {
            val instanceDate = sessionInstance.date?.toLocalDate()
            
            val hierarchy = instanceDate?.let { dateToHierarchyMap[it] }

            
            val sessionItems = state.items.filter { it.entityId == sessionInstance.id }
            val sessionRow = mutableListOf(
                instanceDate?.toString() ?: "No Date",
                "SESSION",
                hierarchy?.block?.name ?: "",
                hierarchy?.week?.name ?: "",
                hierarchy?.day?.name ?: "",
                sessionInstance.name,
                "", ""
            )
            val sessionItemValues = relevantItemFamilies.map { family ->
                sessionItems.find { it.itemFamilyId == family.id }?.value ?: family.defaultValue
            }
            sessionRow.addAll(sessionItemValues)
            csvBuilder.append(sessionRow.joinToString(",")).append("\n")

            
            for (exId in sessionInstance.exerciseIds) {
                val exerciseInstance = state.exercises.find { it.id == exId } ?: continue
                val movement = state.movements.find { it.id == exerciseInstance.movementId }

                
                val exerciseItems = state.items.filter { it.entityId == exId }
                val exerciseRow = mutableListOf(
                    instanceDate?.toString() ?: "No Date",
                    "EXERCISE",
                    hierarchy?.block?.name ?: "",
                    hierarchy?.week?.name ?: "",
                    hierarchy?.day?.name ?: "",
                    sessionInstance.name,
                    movement?.name ?: exerciseInstance.name,
                    ""
                )
                val exerciseItemValues = relevantItemFamilies.map { family ->
                    exerciseItems.find { it.itemFamilyId == family.id }?.value ?: family.defaultValue
                }
                exerciseRow.addAll(exerciseItemValues)
                csvBuilder.append(exerciseRow.joinToString(",")).append("\n")

                
                exerciseInstance.entries.forEach { entry ->
                    val entryItems = state.items.filter { it.entityId == entry.id }
                    val entryRow = mutableListOf(
                        instanceDate?.toString() ?: "No Date",
                        "ENTRY",
                        hierarchy?.block?.name ?: "",
                        hierarchy?.week?.name ?: "",
                        hierarchy?.day?.name ?: "",
                        sessionInstance.name,
                        movement?.name ?: exerciseInstance.name,
                        "${entry.reps}@${entry.intensity}-${entry.rest}"
                    )
                    val entryItemValues = relevantItemFamilies.map { family ->
                        entryItems.find { it.itemFamilyId == family.id }?.value ?: family.defaultValue
                    }
                    entryRow.addAll(entryItemValues)
                    csvBuilder.append(entryRow.joinToString(",")).append("\n")
                }
            }
        }

        
        val fileName = "${program.name.replace(" ", "_").replace("/", "_")}_items.csv"
        val file = File(context.cacheDir, fileName)
        file.writeText(csvBuilder.toString())
        saveCsvToDownloads(context, file)
    }

    private fun saveCsvToDownloads(context: Context, sourceFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, sourceFile.name)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    sourceFile.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
            }
        } else {

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir.mkdirs()
            val destinationFile = File(downloadsDir, sourceFile.name)
            sourceFile.copyTo(destinationFile, overwrite = true)
        }
    }
}