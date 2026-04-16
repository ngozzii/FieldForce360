package com.cst3115.enterprise.fieldforce360.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TicketDao {

    @Query("SELECT * FROM tickets")
    suspend fun getAllTickets(): List<TicketEntity>

    @Query("SELECT * FROM tickets WHERE id = :id LIMIT 1")
    suspend fun getTicketById(id: Int): TicketEntity?

    @Query("SELECT * FROM tickets WHERE isSynced = 0")
    suspend fun getUnsyncedTickets(): List<TicketEntity>

    @Query("UPDATE tickets SET isSynced = 1 WHERE id = :id")
    suspend fun markTicketAsSynced(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: TicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tickets: List<TicketEntity>)

    @Query("DELETE FROM tickets")
    suspend fun clearTickets()

    @Query("UPDATE tickets SET status = :status, isSynced = 0 WHERE id = :id")
    suspend fun updateTicketStatus(id: Int, status: String)
}
