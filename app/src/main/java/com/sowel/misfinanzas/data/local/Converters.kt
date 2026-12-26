package com.sowel.misfinanzas.data.local

import androidx.room.TypeConverter
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.data.local.entity.MovementType
import com.sowel.misfinanzas.data.local.entity.OnlinePlatform
import com.sowel.misfinanzas.data.local.entity.PlanType
import com.sowel.misfinanzas.data.local.entity.Recurrence
import com.sowel.misfinanzas.data.local.entity.WorkspaceType

class Converters {
    @TypeConverter
    fun fromWorkspaceType(value: WorkspaceType): String = value.name
    @TypeConverter
    fun toWorkspaceType(value: String): WorkspaceType = WorkspaceType.valueOf(value)

    @TypeConverter
    fun fromAccountType(value: AccountType): String = value.name
    @TypeConverter
    fun toAccountType(value: String): AccountType = AccountType.valueOf(value)

    @TypeConverter
    fun fromCategoryType(value: CategoryType): String = value.name
    @TypeConverter
    fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun fromMovementType(value: MovementType): String = value.name
    @TypeConverter
    fun toMovementType(value: String): MovementType = MovementType.valueOf(value)

    @TypeConverter
    fun fromOnlinePlatform(value: OnlinePlatform?): String? = value?.name
    @TypeConverter
    fun toOnlinePlatform(value: String?): OnlinePlatform? = value?.let { OnlinePlatform.valueOf(it) }

    @TypeConverter
    fun fromPlanType(value: PlanType): String = value.name
    @TypeConverter
    fun toPlanType(value: String): PlanType = PlanType.valueOf(value)

    @TypeConverter
    fun fromRecurrence(value: Recurrence): String = value.name
    @TypeConverter
    fun toRecurrence(value: String): Recurrence = Recurrence.valueOf(value)
}
