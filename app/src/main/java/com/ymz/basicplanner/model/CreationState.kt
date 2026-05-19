package com.ymz.basicplanner.model

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.ceil
import com.ymz.basicplanner.R

class CreationState {


    var currentUserName by mutableStateOf("Yumzi")
    val movements: SnapshotStateList<MovementEntity> = mutableStateListOf()
    val exercises: SnapshotStateList<ExerciseEntity> = mutableStateListOf()
    val sessions: SnapshotStateList<SessionEntity> = mutableStateListOf()
    val timedSessions: SnapshotStateList<TimedSessionEntity> = mutableStateListOf()
    val days: SnapshotStateList<DayEntity> = mutableStateListOf()
    val weeks: SnapshotStateList<WeekEntity> = mutableStateListOf()
    val blocks: SnapshotStateList<BlockEntity> = mutableStateListOf()
    val programs: SnapshotStateList<ProgramEntity> = mutableStateListOf()
    val activePrograms: SnapshotStateList<ActiveProgram> = mutableStateListOf()
    val items: SnapshotStateList<Item> = mutableStateListOf()
    val itemFamilies: SnapshotStateList<ItemFamily> = mutableStateListOf()
    var selectedActiveProgramId: Long? = null

    companion object {
        const val REST_DAY_ID: Long = -1L
    }
    private var nextId = 1L
    fun newId(): Long = nextId++

    fun createAndHangItem(entityId: Long, activeProgramId: Long?, family: ItemFamily, value: String) {
        val newItem = Item(
            id = newId(),
            activeProgramId = activeProgramId,
            entityId = entityId,
            itemFamilyId = family.id,
            value = value
        )
        items.add(newItem)
    }

    fun createAndHangItem(entity: BaseEntity, activeProgram: ActiveProgram?, family: ItemFamily, value: String) {
        createAndHangItem(entity.id, activeProgram?.id, family, value)
    }

    fun getItemsForEntity(entityId: Long, activeProgramId: Long?): List<Item> {
        return items.filter { it.entityId == entityId && it.activeProgramId == activeProgramId }
    }
    fun updateHangedItem(item: Item, newValue: String) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index != -1) {
            items[index] = item.copy(value = newValue)
        }
    }

    fun deleteHangedItem(item: Item) {
        items.remove(item)
    }
    
    fun createItemFamily(name: String, description: String, itemType: ItemType, defaultValue: String): ItemFamily {
        val newFamily = ItemFamily(
            id = newId(),
            name = name,
            description = description,
            itemType = itemType,
            defaultValue = defaultValue
        )
        itemFamilies.add(newFamily)
        return newFamily
    }

    fun updateItemFamily(itemFamily: ItemFamily, newName: String, newDescription: String, newItemType: ItemType, newDefaultValue: String) {
        val index = itemFamilies.indexOfFirst { it.id == itemFamily.id }
        if (index != -1) {
            itemFamilies[index] = itemFamily.copy(name = newName, description = newDescription, itemType = newItemType, defaultValue = newDefaultValue)
        }
    }
    
    fun deleteItemFamily(itemFamily: ItemFamily) {
        
        items.removeAll { it.itemFamilyId == itemFamily.id }
        
        itemFamilies.remove(itemFamily)
    }
    fun createEntity(kind: EntityKind, name: String, selectedChildIds: List<Long> = emptyList()): BaseEntity {
        val entity = when (kind) {
            EntityKind.MOVEMENT -> MovementEntity(newId(), name, currentUserName)
            EntityKind.EXERCISE -> {
                val movementId = selectedChildIds.firstOrNull() ?: -1L
                ExerciseEntity(newId(), movementId, name, currentUserName)
            }
            EntityKind.SESSION  -> SessionEntity(newId(), name, currentUserName, selectedChildIds.toMutableList())
            EntityKind.DAY      -> DayEntity(newId(), name, currentUserName, selectedChildIds.toMutableList())
            EntityKind.WEEK     -> WeekEntity(newId(), name, currentUserName, selectedChildIds.toMutableList())
            EntityKind.BLOCK    -> BlockEntity(newId(), name, currentUserName, selectedChildIds.toMutableList())
            EntityKind.PROGRAM  -> ProgramEntity(newId(), name, currentUserName, selectedChildIds.toMutableList())
        }
        when (kind) {
            EntityKind.MOVEMENT -> movements.add(entity as MovementEntity)
            EntityKind.EXERCISE -> exercises.add(entity as ExerciseEntity)
            EntityKind.SESSION  -> sessions.add(entity as SessionEntity)
            EntityKind.DAY      -> days.add(entity as DayEntity)
            EntityKind.WEEK     -> weeks.add(entity as WeekEntity)
            EntityKind.BLOCK    -> blocks.add(entity as BlockEntity)
            EntityKind.PROGRAM  -> programs.add(entity as ProgramEntity)
        }
        return entity
    }

    fun copyEntity(kind: EntityKind, entity: BaseEntity) {
        val newName = "(Copy) ${entity.name}"
        when (kind) {
            EntityKind.MOVEMENT -> {
                val original = entity as MovementEntity
                movements.add(original.copy(id = newId(), name = newName))
            }
            EntityKind.EXERCISE -> {
                val original = entity as ExerciseEntity
                val newExercise = original.copy(
                    id = newId(),
                    name = newName,
                    entries = original.entries.map { it.copy(id = newId()) }.toMutableList()
                )
                exercises.add(newExercise)
            }
            EntityKind.SESSION -> {
                val original = entity as SessionEntity
                sessions.add(original.copy(
                    id = newId(),
                    name = newName,
                    exerciseIds = original.exerciseIds.toMutableList()
                ))
            }
            EntityKind.DAY -> {
                val original = entity as DayEntity
                val newTimedSessionIds = original.timedSessionIds.mapNotNull { tsId ->
                    timedSessions.find { it.id == tsId }?.let {
                        val newTs = it.copy(id = newId())
                        timedSessions.add(newTs)
                        newTs.id
                    }
                }
                days.add(original.copy(
                    id = newId(),
                    name = newName,
                    timedSessionIds = newTimedSessionIds.toMutableList()
                ))
            }
            EntityKind.WEEK -> {
                val original = entity as WeekEntity
                weeks.add(original.copy(
                    id = newId(),
                    name = newName,
                    dayIds = original.dayIds.toMutableList()
                ))
            }
            EntityKind.BLOCK -> {
                val original = entity as BlockEntity
                blocks.add(original.copy(
                    id = newId(),
                    name = newName,
                    weekIds = original.weekIds.toMutableList()
                ))
            }
            EntityKind.PROGRAM -> {
                val original = entity as ProgramEntity
                programs.add(original.copy(
                    id = newId(),
                    name = newName,
                    blockIds = original.blockIds.toMutableList()
                ))
            }
        }
    }

    fun getEntities(kind: EntityKind): List<BaseEntity> = when (kind) {
        EntityKind.MOVEMENT -> movements
        EntityKind.EXERCISE -> exercises
        EntityKind.SESSION  -> sessions
        EntityKind.DAY      -> days
        EntityKind.WEEK     -> weeks
        EntityKind.BLOCK    -> blocks
        EntityKind.PROGRAM  -> programs
    }

    fun availableChildren(kind: EntityKind): List<BaseEntity> = when (kind) {
        EntityKind.MOVEMENT -> emptyList()
        EntityKind.EXERCISE -> movements
        EntityKind.SESSION  -> exercises
        EntityKind.DAY      -> sessions
        EntityKind.WEEK     -> days + sessions
        EntityKind.BLOCK    -> weeks
        EntityKind.PROGRAM  -> blocks + weeks
    }

    fun childrenOf(kind: EntityKind, parent: BaseEntity): List<BaseEntity> = when (kind) {
        
        EntityKind.MOVEMENT -> emptyList()

        
        EntityKind.EXERCISE -> {
            val ex = parent as ExerciseEntity
            val movement = movements.find { it.id == ex.movementId }
            if (movement != null) listOf(movement) else emptyList()
        }
        EntityKind.SESSION -> {
            val s = parent as SessionEntity
            s.exerciseIds.mapNotNull { id -> exercises.find { it.id == id } }
        }
        EntityKind.DAY -> {
            val d = parent as DayEntity
            d.timedSessionIds
                .mapNotNull { id -> timedSessions.find { it.id == id } }
                .sortedBy { it.time }
        }
        EntityKind.WEEK -> {
            val w = parent as WeekEntity
            w.dayIds.mapNotNull { id ->
                if (id == REST_DAY_ID) {
                    DayEntity(id = REST_DAY_ID, name = "", owner = null)
                } else {
                    days.find { it.id == id }
                }
            }
        }
        EntityKind.BLOCK -> {
            val m = parent as BlockEntity
            m.weekIds.mapNotNull { id -> weeks.find { it.id == id } }
        }
        EntityKind.PROGRAM -> {
            val p = parent as ProgramEntity
            p.blockIds.mapNotNull { id -> blocks.find { it.id == id } }
        }
    }



    fun updateEntity(
        kind: EntityKind,
        entity: BaseEntity,
        newName: String,
        selectedChildIds: List<Long>?
    ) {
        entity.name = newName
        var entityToSave = entity

        if (selectedChildIds != null) {
            when (kind) {
                EntityKind.MOVEMENT -> Unit
                EntityKind.EXERCISE -> {
                    
                    if (entity is ExerciseEntity && selectedChildIds.isNotEmpty()) {
                        val newMovementId = selectedChildIds.first()
                        
                        entityToSave = entity.copy(movementId = newMovementId)
                        entityToSave.name = newName
                    }
                }
                EntityKind.SESSION -> {
                    (entity as SessionEntity).exerciseIds.clear()
                    entity.exerciseIds.addAll(selectedChildIds)
                }
                EntityKind.DAY -> {
                    (entity as DayEntity).timedSessionIds.clear()
                    entity.timedSessionIds.addAll(selectedChildIds)
                }
                EntityKind.WEEK -> {
                    (entity as WeekEntity).dayIds.clear()
                    entity.dayIds.addAll(selectedChildIds)
                }
                EntityKind.BLOCK -> {
                    (entity as BlockEntity).weekIds.clear()
                    entity.weekIds.addAll(selectedChildIds)
                }
                EntityKind.PROGRAM -> {
                    (entity as ProgramEntity).blockIds.clear()
                    entity.blockIds.addAll(selectedChildIds)
                }
            }
        }

        
        val list = getEntities(kind) as? SnapshotStateList<BaseEntity>
        
        val index = list?.indexOfFirst { it.id == entity.id } ?: -1

        if (index != -1 && list != null) {
            
            list[index] = entityToSave
        }

        refreshActiveProgramsStatus()

    }

    fun deleteEntity(kind: EntityKind, entity: BaseEntity) {
        val id = entity.id
        items.removeAll { it.entityId == id }
        when (kind) {
            EntityKind.MOVEMENT -> {
                movements.remove(entity)
                exercises.removeAll { it.movementId == id }
            }
            EntityKind.EXERCISE -> {
                exercises.remove(entity)
                sessions.forEach { it.exerciseIds.removeAll { exId -> exId == id } }
            }
            EntityKind.SESSION -> {
                val timedSessionIdsToDelete = timedSessions.filter { it.sessionId == id }.map { it.id }
                val wrapperDaysToDelete = days.filter { day ->
                    day.id < 0 && day.timedSessionIds.any { it in timedSessionIdsToDelete }
                }

                sessions.remove(entity)
                timedSessions.removeAll { it.sessionId == id }
                days.forEach { it.timedSessionIds.removeAll(timedSessionIdsToDelete) }

                wrapperDaysToDelete.forEach { deleteEntity(EntityKind.DAY, it) }
            }
            EntityKind.DAY -> {
                days.remove(entity)
                weeks.forEach { it.dayIds.removeAll { dayId -> dayId == id } }
            }
            EntityKind.WEEK -> {
                if (entity is WeekEntity) {
                    val wrapperDaysToDelete = entity.dayIds
                        .mapNotNull { dayId -> days.find { it.id == dayId } }
                        .filter { it.id < 0 }
                    wrapperDaysToDelete.forEach { deleteEntity(EntityKind.DAY, it) }
                }
                val wrapperBlocksToDelete = blocks.filter { block ->
                    block.id < 0 && block.weekIds.contains(id)
                }

                weeks.remove(entity)
                blocks.forEach { it.weekIds.removeAll { weekId -> weekId == id } }

                wrapperBlocksToDelete.forEach { deleteEntity(EntityKind.BLOCK, it) }
            }
            EntityKind.BLOCK -> {
                blocks.remove(entity)
                programs.forEach { it.blockIds.removeAll { blockId -> blockId == id } }
            }
            EntityKind.PROGRAM -> {
                if (entity is ProgramEntity) {
                    val wrapperBlocksToDelete = entity.blockIds
                        .mapNotNull { blockId -> blocks.find { it.id == blockId } }
                        .filter { it.id < 0 }
                    wrapperBlocksToDelete.forEach { deleteEntity(EntityKind.BLOCK, it) }
                }
                programs.remove(entity as ProgramEntity)
                activePrograms.removeAll { it.programId == id }
            }
        }
        refreshActiveProgramsStatus()
    }

    fun getActiveProgramForSession(sessionId: Long): ActiveProgram? {
        return activePrograms.find { it.sessionIds.contains(sessionId) }
    }
    
    fun getUniqueMovementIdsForProgram(program: ProgramEntity): List<Long> {
        val movementIds = mutableSetOf<Long>()

        program.blockIds.forEach { blockId ->
            val block = blocks.find { it.id == blockId } ?: return@forEach
            block.weekIds.forEach { weekId ->
                val week = weeks.find { it.id == weekId } ?: return@forEach
                week.dayIds.forEach { dayId ->
                    if (dayId == CreationState.REST_DAY_ID) return@forEach
                    val day = days.find { it.id == dayId } ?: return@forEach
                    day.timedSessionIds.forEach { tsId ->
                        val ts = timedSessions.find { it.id == tsId } ?: return@forEach
                        val session = sessions.find { it.id == ts.sessionId } ?: return@forEach
                        session.exerciseIds.forEach { exId ->
                            val ex = exercises.find { it.id == exId }
                            if (ex != null) {
                                
                                movementIds.add(ex.movementId)
                            }
                        }
                    }
                }
            }
        }
        return movementIds.toList().sorted()
    }


    private fun calculateSingleExerciseRms(
        program: ProgramEntity,
        settings: RmSettings,
        startDate: LocalDate,
        existingList: List<Int>? = null
    ): List<Int> {
        
        var totalDays = 0
        var totalBlocks = 0
        var totalWeeks = 0
        program.blockIds.forEach { bid ->
            val block = blocks.find { it.id == bid } ?: return@forEach
            totalBlocks++
            block.weekIds.forEach { totalWeeks++; totalDays += 7 }
        }
        if (totalDays == 0) return emptyList()

        
        if (settings.strategy == InterpolationStrategy.CONST) {
            return List(totalDays) { settings.start }
        }

        
        
        if (settings.strategy == InterpolationStrategy.CUSTOM && existingList != null && existingList.isNotEmpty()) {
            val oldStartVal = existingList.first().toDouble()
            val oldEndVal = existingList.last().toDouble()
            val oldRange = oldEndVal - oldStartVal
            val newRange = (settings.target - settings.start).toDouble()

            
            val projectedList = if (oldRange == 0.0) {
                
                List(existingList.size) {
                    
                    val ratio = it.toDouble() / (existingList.size - 1).coerceAtLeast(1)
                    ceil(settings.start + (ratio * newRange)).toInt().coerceAtLeast(0)
                }
            } else {
                existingList.map { oldVal ->
                    val ratio = (oldVal - oldStartVal) / oldRange
                    
                    
                    ceil(settings.start + (ratio * newRange)).toInt().coerceAtLeast(0)
                }
            }

            
            return if (projectedList.size == totalDays) {
                projectedList
            } else if (projectedList.size < totalDays) {
                
                val lastVal = projectedList.last()
                projectedList + List(totalDays - projectedList.size) { lastVal }
            } else {
                
                projectedList.take(totalDays)
            }
        }

        
        val result = mutableListOf<Int>()
        val diff = settings.target - settings.start
        var progWeekIdx = 0
        var progBlockIdx = 0
        var cursorDate = startDate.with(java.time.DayOfWeek.MONDAY)
        var currentDayIdx = 0

        program.blockIds.forEach { bid ->
            val block = blocks.find { it.id == bid } ?: return@forEach
            block.weekIds.forEach { wid ->
                repeat(7) {
                    val ratio = when (settings.strategy) {
                        InterpolationStrategy.BLOCK -> if (totalBlocks > 1) progBlockIdx.toDouble() / (totalBlocks - 1) else 1.0
                        InterpolationStrategy.WEEK -> if (totalWeeks > 1) progWeekIdx.toDouble() / (totalWeeks - 1) else 1.0
                        else -> if (totalDays > 1) currentDayIdx.toDouble() / (totalDays - 1) else 1.0
                    }
                    
                    val value = ceil(settings.start + (diff * ratio)).toInt().coerceAtLeast(0)

                    if (!cursorDate.isBefore(startDate)) {
                        result.add(value)
                    }

                    val nextDate = cursorDate.plusDays(1)
                    if (nextDate.dayOfWeek == java.time.DayOfWeek.MONDAY) progWeekIdx++
                    cursorDate = nextDate
                    currentDayIdx++
                }
            }
            progBlockIdx++
        }

        
        return if (result.size > totalDays) result.take(totalDays)
        else if (result.size < totalDays) result + List(totalDays - result.size) { result.lastOrNull() ?: settings.target }
        else result
    }

    fun startProgram(
        program: ProgramEntity,
        startDate: LocalDate,
        name: String = program.name,
        
        rmSettings: Map<Long, RmSettings> = emptyMap()
    ): ActiveProgram {

        val dailyRms = rmSettings.mapValues { (movementId, settings) ->
            
            val list = calculateSingleExerciseRms(program, settings, startDate)
            if (list.isEmpty()) {

            } else if (list.contains(0)) {

            } else {

            }

            list
        }

        val active = ActiveProgram(
            id = newId(),
            programId = program.id,
            startDate = startDate,
            name = name,
            rmSettings = rmSettings,
            exerciseDailyRms = dailyRms
        )
        activePrograms.add(active)
        return active
    }

    fun updateActiveProgram(
        activeProgram: ActiveProgram,
        newName: String,
        newStartDate: LocalDate,
        newRmSettings: Map<Long, RmSettings>
    ) {
        val index = activePrograms.indexOfFirst { it.id == activeProgram.id }
        if (index == -1) return

        val program = programs.find { it.id == activeProgram.programId } ?: return
        val oldAp = activePrograms[index]
        
        val updatedDailyRms = oldAp.exerciseDailyRms.toMutableMap()
        val finalRmSettings = mutableMapOf<Long, RmSettings>()
        
        updatedDailyRms.keys.retainAll(newRmSettings.keys)

        newRmSettings.forEach { (movementId, newSetting) ->
            val oldSetting = oldAp.rmSettings[movementId]


            if (newSetting.strategy == InterpolationStrategy.CUSTOM) {
                
                if (oldSetting != null) {
                    finalRmSettings[movementId] = oldSetting
                } else {
                    
                    finalRmSettings[movementId] = newSetting
                }

                
                
            }

            
            
            else {
                
                finalRmSettings[movementId] = newSetting

                
                if (oldSetting != newSetting || oldAp.startDate != newStartDate) {
                    updatedDailyRms[movementId] = calculateSingleExerciseRms(
                        program = program,
                        settings = newSetting,
                        startDate = newStartDate,
                        existingList = null 
                    )
                }
            }
        }

        activePrograms[index] = oldAp.copy(
            name = newName,
            startDate = newStartDate,
            rmSettings = finalRmSettings, 
            exerciseDailyRms = updatedDailyRms,
            requiresUpdate = false
        )
    }

    fun refreshActiveProgramsStatus() {
        for (i in activePrograms.indices) {
            val ap = activePrograms[i]
            val program = programs.find { it.id == ap.programId } ?: continue

            
            var newTotalDays = 0
            program.blockIds.forEach { bid ->
                blocks.find { it.id == bid }?.weekIds?.forEach { newTotalDays += 7 }
            }

            val actualMovementIds = getUniqueMovementIdsForProgram(program).toSet()
            val updatedRms = ap.exerciseDailyRms.toMutableMap()
            val updatedSettings = ap.rmSettings.toMutableMap()
            var structureChanged = false

            
            val keysToRemove = updatedSettings.keys.filter { it !in actualMovementIds }
            if (keysToRemove.isNotEmpty()) {
                structureChanged = true
                keysToRemove.forEach { key -> updatedRms.remove(key); updatedSettings.remove(key) }
            }

            
            
            val newMovementIds = actualMovementIds.filter { it !in updatedSettings }
            if (newMovementIds.isNotEmpty()) {
                structureChanged = true
                newMovementIds.forEach { mId ->
                    updatedSettings[mId] = RmSettings(start = 0, target = 0, strategy = InterpolationStrategy.CONST)
                    updatedRms[mId] = List(newTotalDays) { 0 }
                }
            }

            
            updatedRms.forEach { (mId, list) ->
                if (list.size != newTotalDays) {
                    structureChanged = true
                    val settings = updatedSettings[mId]

                    
                    val safeSettings = settings ?: RmSettings(0, 0, InterpolationStrategy.CONST).also {
                        updatedSettings[mId] = it
                    }

                    
                    if (safeSettings.strategy == InterpolationStrategy.CUSTOM) {
                        
                        if (list.size < newTotalDays) {
                            
                            val lastVal = list.lastOrNull() ?: safeSettings.target
                            updatedRms[mId] = list + List(newTotalDays - list.size) { lastVal }
                        } else {
                            
                            updatedRms[mId] = list.take(newTotalDays)
                        }
                    } else {
                        
                        
                        updatedRms[mId] = calculateSingleExerciseRms(
                            program = program,
                            settings = safeSettings,
                            startDate = ap.startDate,
                            existingList = null 
                        )
                    }
                }
            }

            if (ap.requiresUpdate || structureChanged) {
                activePrograms[i] = ap.copy(
                    requiresUpdate = false,
                    exerciseDailyRms = updatedRms,
                    rmSettings = updatedSettings
                )
            }
        }
    }

    fun createSessionInstance(
        originalSession: SessionEntity,
        
        dailyRms: Map<Long, Int>,
        sessionDate: java.time.LocalDateTime,
        activeProgramId: Long
    ): SessionEntity {

        val newSessionId = -newId()
        val newExerciseIds = mutableListOf<Long>()

        originalSession.exerciseIds.forEach { originalExId ->
            val originalEx = exercises.find { it.id == originalExId }
            if (originalEx != null) {
                val newExId = -newId()


                val newEntries = mutableListOf<SetEntry>()

                originalEx.entries.forEach { entry ->
                    repeat(entry.sets) {

                        newEntries.add(
                            entry.copy(
                                id = newId(),
                                sets = 1,
                                finished = false
                            )
                        )
                    }
                }


                val newEx = originalEx.copy(
                    id = newExId,
                    entries = newEntries,
                    finished = false
                )

                exercises.add(newEx)
                newExerciseIds.add(newExId)
            }
        }

        val newSessionInstance = originalSession.copy(
            id = newSessionId,
            exerciseIds = newExerciseIds,
            date = sessionDate,
            finished = false,
            baseRms = dailyRms 
        )

        sessions.add(newSessionInstance)

        val activeProgramIndex = activePrograms.indexOfFirst { it.id == activeProgramId }
        if (activeProgramIndex != -1) {
            activePrograms[activeProgramIndex].sessionIds.add(newSessionId)
        }

        return newSessionInstance
    }


    fun deleteActiveProgram(activeProgram: ActiveProgram) {
        val sessionsToDeleteIds = activeProgram.sessionIds
        if (sessionsToDeleteIds.isNotEmpty()) {
            val sessionsToDelete = sessions.filter { it.id in sessionsToDeleteIds }
            val exercisesToDeleteIds = sessionsToDelete.flatMap { it.exerciseIds }

            if (exercisesToDeleteIds.isNotEmpty()) {
                exercises.removeAll { it.id in exercisesToDeleteIds }
            }

            sessions.removeAll { it.id in sessionsToDeleteIds }
        }
        items.removeAll { it.activeProgramId == activeProgram.id }
        activePrograms.remove(activeProgram)
    }

    fun toAppState(): AppState {
        return AppState(
            movements = movements.toList(),
            exercises = exercises.toList(),
            sessions = sessions.toList(),
            timedSessions = timedSessions.toList(),
            days = days.toList(),
            weeks = weeks.toList(),
            blocks = blocks.toList(),
            programs = programs.toList(),
            activePrograms = activePrograms.toList(),
            itemFamilies = itemFamilies.toList(),
            items = items.toList(),
            selectedActiveProgramId = selectedActiveProgramId,
            nextId = nextId,
            currentUserName = currentUserName
        )
    }

    fun loadFrom(app: AppState) {
        movements.clear(); movements.addAll(app.movements) 
        exercises.clear(); exercises.addAll(app.exercises)
        sessions.clear(); sessions.addAll(app.sessions)
        timedSessions.clear(); timedSessions.addAll(app.timedSessions)
        days.clear(); days.addAll(app.days)
        weeks.clear(); weeks.addAll(app.weeks)
        blocks.clear(); blocks.addAll(app.blocks)
        programs.clear(); programs.addAll(app.programs)
        itemFamilies.clear(); itemFamilies.addAll(app.itemFamilies)
        activePrograms.clear(); activePrograms.addAll(app.activePrograms)
        items.clear(); items.addAll(app.items)
        selectedActiveProgramId = app.selectedActiveProgramId
        currentUserName = app.currentUserName
        nextId = app.nextId
    }

    fun reset() {
        movements.clear(); exercises.clear(); sessions.clear(); timedSessions.clear() 
        days.clear(); weeks.clear(); blocks.clear(); programs.clear(); activePrograms.clear()
        itemFamilies.clear()
        items.clear()
        nextId = 1L
    }

    
    fun firstTimeSetup(context: Context) {

        if (programs.isNotEmpty()) return
        
        val sampleProgram = populateWithSampleProgram()

        val rmSettings = mutableMapOf<Long, RmSettings>()

        movements.find { it.name.contains("Bench Press") }?.let {
            rmSettings[it.id] = RmSettings(start = 80, target = 90, strategy = InterpolationStrategy.WEEK)
        }
        movements.find { it.name.contains("Overhead Press") }?.let {
            rmSettings[it.id] = RmSettings(start = 50, target = 55, strategy = InterpolationStrategy.WEEK)
        }
        movements.find { it.name.contains("Deadlift") }?.let {
            rmSettings[it.id] = RmSettings(start = 120, target = 140, strategy = InterpolationStrategy.BLOCK)
        }
        movements.find { it.name.contains("Weighted Pull-ups") }?.let {
            rmSettings[it.id] = RmSettings(start = 5, target = 10, strategy = InterpolationStrategy.DAY) 
        }
        movements.find { it.name.contains("Barbell Row") }?.let {
            rmSettings[it.id] = RmSettings(start = 60, target = 70, strategy = InterpolationStrategy.WEEK)
        }
        movements.find { it.name.contains("Back Squat") }?.let {
            rmSettings[it.id] = RmSettings(start = 100, target = 115, strategy = InterpolationStrategy.BLOCK)
        }
        movements.find { it.name.contains("Walking Lunges") }?.let {
            rmSettings[it.id] = RmSettings(start = 20, target = 20, strategy = InterpolationStrategy.CONST) 
        }

        
        val activeProgram = startProgram(
            program = sampleProgram,
            startDate = LocalDate.now(),
            name = context.getString(R.string.sample_program_name),
            rmSettings = rmSettings
        )
        selectedActiveProgramId = activeProgram.id
    }

    
    fun populateWithSampleProgram(): ProgramEntity {
        
        val mBench = createEntity(EntityKind.MOVEMENT, "Barbell Bench Press")
        val mOhp = createEntity(EntityKind.MOVEMENT, "Overhead Press")
        val mDeadlift = createEntity(EntityKind.MOVEMENT, "Deadlift")
        val mPullUp = createEntity(EntityKind.MOVEMENT, "Weighted Pull-ups")
        val mRow = createEntity(EntityKind.MOVEMENT, "Barbell Row")
        val mSquat = createEntity(EntityKind.MOVEMENT, "Back Squat")
        val mLunge = createEntity(EntityKind.MOVEMENT, "Walking Lunges")

        
        val benchPress = createEntity(EntityKind.EXERCISE, "Classic", listOf(mBench.id)) as ExerciseEntity
        benchPress.entries += SetEntry(sets = 3, reps = 8, intensity = 75, rest = 120)

        val ohp = createEntity(EntityKind.EXERCISE, "Hard", listOf(mOhp.id)) as ExerciseEntity
        ohp.entries += SetEntry(sets = 4, reps = 6, intensity = 80, rest = 180)

        val deadlift = createEntity(EntityKind.EXERCISE, "Soft", listOf(mDeadlift.id)) as ExerciseEntity
        deadlift.entries += SetEntry(sets = 1, reps = 5, intensity = 85, rest = 240)

        val pullUps = createEntity(EntityKind.EXERCISE, "", listOf(mPullUp.id)) as ExerciseEntity
        pullUps.entries += SetEntry(sets = 3, reps = 6, intensity = 0, rest = 120)

        val barbellRow = createEntity(EntityKind.EXERCISE, "", listOf(mRow.id)) as ExerciseEntity
        barbellRow.entries += SetEntry(sets = 4, reps = 8, intensity = 70, rest = 90)

        val squat = createEntity(EntityKind.EXERCISE, "Easy", listOf(mSquat.id)) as ExerciseEntity
        squat.entries += SetEntry(sets = 3, reps = 5, intensity = 80, rest = 180)

        val lunges = createEntity(EntityKind.EXERCISE, "", listOf(mLunge.id)) as ExerciseEntity
        lunges.entries += SetEntry(sets = 3, reps = 20, intensity = 0, rest = 90)

        
        val sessionPushA = createEntity(EntityKind.SESSION, "Push A",
            listOf(benchPress.id, ohp.id)) as SessionEntity

        val sessionPullA = createEntity(EntityKind.SESSION, "Pull A",
            listOf(deadlift.id, pullUps.id, barbellRow.id)) as SessionEntity

        val sessionLegsA = createEntity(EntityKind.SESSION, "Legs A",
            listOf(squat.id, lunges.id)) as SessionEntity

        val sessionFullBodyA = createEntity(EntityKind.SESSION, "Full Body A",
            listOf(squat.id, benchPress.id, barbellRow.id)) as SessionEntity

        val sessionFullBodyB = createEntity(EntityKind.SESSION, "Full Body B",
            listOf(deadlift.id, ohp.id, pullUps.id)) as SessionEntity

        
        val defaultTime = LocalTime.of(18, 0)

        fun makeDay(dayName: String, session: SessionEntity): DayEntity {
            val ts = TimedSessionEntity(
                id = newId(),
                name = session.name,
                time = defaultTime,
                sessionId = session.id,
                owner = currentUserName
            )
            timedSessions += ts
            return createEntity(EntityKind.DAY, dayName, listOf(ts.id)) as DayEntity
        }

        val sbdLoadDaySquatFocus = makeDay("SBD Load - Squat Focus", sessionLegsA)
        val sbdLoadDayBenchFocus = makeDay("SBD Load - Bench Focus", sessionPushA)
        val sbdLoadDayDeadliftFocus = makeDay("SBD Load - Deadlift Focus", sessionPullA)
        val sbdDeloadDay1 = makeDay("SBD Deload - Light Full Body 1", sessionFullBodyA)
        val sbdDeloadDay2 = makeDay("SBD Deload - Light Full Body 2", sessionFullBodyB)

        
        val sbdLoadWeek = createEntity(EntityKind.WEEK, "SBD Load Week",
            listOf(sbdLoadDaySquatFocus.id, REST_DAY_ID, sbdLoadDayBenchFocus.id, REST_DAY_ID, sbdLoadDayDeadliftFocus.id, REST_DAY_ID, REST_DAY_ID))

        val sbdDeloadWeek = createEntity(EntityKind.WEEK, "SBD Deload Week",
            listOf(sbdDeloadDay1.id, REST_DAY_ID, REST_DAY_ID, sbdDeloadDay2.id, REST_DAY_ID, REST_DAY_ID, REST_DAY_ID))

        
        val sbdLoadBlock = createEntity(EntityKind.BLOCK, "SBD Load Phase (3 Weeks)",
            listOf(sbdLoadWeek.id, sbdLoadWeek.id, sbdLoadWeek.id))

        val sbdDeloadBlock = createEntity(EntityKind.BLOCK, "SBD Deload Phase (1 Week)",
            listOf(sbdDeloadWeek.id))

        
        return createEntity(EntityKind.PROGRAM, "SBD 4-Week Load/Deload Cycle",
            listOf(sbdLoadBlock.id, sbdDeloadBlock.id)) as ProgramEntity
    }


}