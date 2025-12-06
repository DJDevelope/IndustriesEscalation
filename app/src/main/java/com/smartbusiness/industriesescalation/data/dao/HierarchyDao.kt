package com.smartbusiness.industriesescalation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.smartbusiness.industriesescalation.data.entity.Hierarchy

@Dao
interface HierarchyDao {
    @Insert
    suspend fun insertHierarchy(hierarchy: Hierarchy)

    @Query("SELECT superiorId FROM hierarchy WHERE subordinateId = :subordinateId")
    suspend fun getSuperiorId(subordinateId: String): String?

    @Query("SELECT subordinateId FROM hierarchy WHERE superiorId = :superiorId")
    suspend fun getSubordinates(superiorId: String): List<String>
}
