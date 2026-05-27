package com.example.data

import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(
    private val noteDao: NoteDao,
    private val taskDao: TaskDao
) {
    // Notes
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)
    
    fun getNote(id: Int): Flow<Note?> = noteDao.getNoteById(id)

    suspend fun saveNote(note: Note) {
        if (note.id == 0) {
            noteDao.insertNote(note)
        } else {
            noteDao.updateNote(note)
        }
    }

    suspend fun deleteNote(id: Int) = noteDao.deleteNoteById(id)

    // Tasks
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    fun getTasksForDate(startOfDay: Long, endOfDay: Long): Flow<List<Task>> = 
        taskDao.getTasksForDateRange(startOfDay, endOfDay)

    suspend fun saveTask(task: Task) {
        if (task.id == 0) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
        }
    }

    suspend fun deleteTask(id: Int) = taskDao.deleteTaskById(id)
}
