package com.intermarche.moninter.data.search

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import com.intermarche.moninter.domain.search.LastSearchQuery
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Observable
import io.reactivex.Single
import java.sql.Timestamp

@Entity(tableName = "user_query")
data class UserQuery(@PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
                     val query: String,
                     val accountId: String,
                     val timestamp: Long)

@Dao
interface UserQueryDao {
    @Insert
    fun insertRecentQuery(userQuery: UserQuery): Completable

    @Query("SELECT * from user_query where accountId = :accountId ORDER BY timestamp DESC LIMIT 5 ")
    fun loadFiveUserQueryByUser(accountId: String): Flowable<List<UserQuery>>

    @Query("SELECT * from user_query where accountId = :accountId ORDER BY timestamp DESC")
    fun loadAllUserQueryByUser(accountId: String): Flowable<List<UserQuery>>

    @Query(value = "SELECT * from user_query where `query`=:query AND accountId=:accountId")
    fun findUserQueryByQuery(query: String, accountId: String): Observable<List<UserQuery>>

    @Query("SELECT * from user_query where id in (:ids)")
    fun findUserQueryById(ids: List<Long>): Flowable<List<UserQuery>>

    @Update
    fun updateUserQueryTimeStamp(userQuery: UserQuery): Single<Int>

    @Delete
    fun deleteUserQueries(userQuery: List<UserQuery>): Single<Int>

}

fun UserQuery.toLastSearchQuery(): LastSearchQuery {
    return LastSearchQuery(id, query, timestamp)
}