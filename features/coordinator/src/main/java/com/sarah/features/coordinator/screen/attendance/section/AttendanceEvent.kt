package com.sarah.features.coordinator.screen.attendance.section

sealed class AttendanceEvent {
    data class OnToggleAttendance(
        val participantId: String,
        val isPresent: Boolean,
    ) : AttendanceEvent()

    data class OnGroupFilterSelect(val group: String?) : AttendanceEvent()
}