package com.example.data

import androidx.room.TypeConverter

class Converters {
  @TypeConverter
  fun fromMovementType(type: MovementType): String = type.name

  @TypeConverter
  fun toMovementType(value: String): MovementType =
    MovementType.entries.firstOrNull { it.name == value } ?: MovementType.ADJUSTMENT
}
