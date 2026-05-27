package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FileBoardDao {
    @Query("SELECT * FROM board_projects ORDER BY lastUpdated DESC")
    fun getAllProjects(): Flow<List<BoardProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: BoardProject): Long

    @Delete
    suspend fun deleteProject(project: BoardProject)

    @Query("SELECT * FROM file_board_cards WHERE boardId = :boardId ORDER BY addedDate DESC")
    fun getCardsForBoard(boardId: Int): Flow<List<FileBoardCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: FileBoardCard): Long

    @Update
    suspend fun updateCard(card: FileBoardCard)

    @Delete
    suspend fun deleteCard(card: FileBoardCard)

    @Query("DELETE FROM file_board_cards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: Int)

    @Query("SELECT COUNT(*) FROM file_board_cards WHERE boardId = :boardId")
    suspend fun getCardCountForBoard(boardId: Int): Int
}
