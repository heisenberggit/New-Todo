package org.newtodo.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update

@Dao
interface TodoListDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(list: TodoList): Long

    @Update
    suspend fun update(list: TodoList)

    @Query("DELETE FROM lists WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM lists")
    suspend fun getAll(): List<TodoList>

    @Query("SELECT * FROM lists WHERE id = :id")
    suspend fun getById(id: String): TodoList?
}

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM tasks ORDER BY `order` ASC")
    suspend fun getAll(): List<Task>

    @Query("SELECT * FROM tasks WHERE listId = :listId ORDER BY `order` ASC")
    suspend fun getByListId(listId: String): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: String): Task?

    @Query(
        "UPDATE tasks SET completed = CASE WHEN completed = 0 THEN 1 ELSE 0 END, " +
            "completionDate = CASE WHEN completed = 0 THEN :now ELSE NULL END, modifiedAt = :now WHERE id = :id"
    )
    suspend fun toggleCompleted(id: String, now: Long)

    @Query("UPDATE tasks SET priority = CASE WHEN priority = 0 THEN 1 ELSE 0 END, modifiedAt = :now WHERE id = :id")
    suspend fun togglePriority(id: String, now: Long)

    @Query("SELECT MAX(`order`) FROM tasks WHERE listId = :listId AND deletionDate IS NULL")
    suspend fun maxOrder(listId: String): Int?

    @Query("SELECT MIN(`order`) FROM tasks WHERE listId = :listId AND deletionDate IS NULL")
    suspend fun minOrder(listId: String): Int?
}