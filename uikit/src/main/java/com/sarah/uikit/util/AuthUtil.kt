package com.sarah.uikit.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.job

suspend fun CoroutineScope.cancelAllListenersAndSignOut(signOut: suspend () -> Unit) {
    coroutineScope {
        val scopeJob = this@cancelAllListenersAndSignOut.coroutineContext.job
        
        val currentJob = coroutineContext.job
        val listenerJobs = scopeJob.children
            .filter { it != currentJob }
            .toList()
        
        listenerJobs.forEach { it.cancelAndJoin() }
        
        signOut()
    }
}
