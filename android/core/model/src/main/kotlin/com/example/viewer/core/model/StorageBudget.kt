package com.example.viewer.core.model

object StorageBudget {
    fun canWrite(free: Long, reserve: Long, next: Long): Boolean {
        if (free < 0L || reserve < 0L || next < 0L) return false
        if (free < reserve) return false
        return next <= free - reserve
    }
}
