package com.sarah.uikit.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.job

/**
 * Helper to safely cancel all active listener jobs in the scope before signing out.
 * This prevents PERMISSION_DENIED crashes during logout.
 */
suspend fun CoroutineScope.cancelAllListenersAndSignOut(signOut: suspend () -> Unit) {
    coroutineScope {
        // Get the Job of the calling scope (e.g., viewModelScope)
        val scopeJob = this@cancelAllListenersAndSignOut.coroutineContext.job
        
        // Identify all children except the one currently executing this function
        val currentJob = coroutineContext.job
        val listenerJobs = scopeJob.children
            .filter { it != currentJob }
            .toList()
        
        // Synchronously wait for all listeners to stop
        listenerJobs.forEach { it.cancelAndJoin() }
        
        // Now it's safe to sign out
        signOut()
    }
}
