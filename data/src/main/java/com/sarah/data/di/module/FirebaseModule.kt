package com.sarah.data.di.module

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.memoryCacheSettings
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecondaryAuth

private const val SECONDARY_APP_NAME = "secondary_for_admin_actions"

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance().also { db ->
            db.firestoreSettings = firestoreSettings {
                setLocalCacheSettings(memoryCacheSettings {})
            }
        }
}

@Module
@InstallIn(SingletonComponent::class)
object SecondaryFirebaseModule {

    @Provides
    @Singleton
    @SecondaryAuth
    fun provideSecondaryFirebaseAuth(
        @ApplicationContext context: Context,
    ): FirebaseAuth {
        val secondaryApp = try {
            FirebaseApp.getInstance(SECONDARY_APP_NAME)
        } catch (_: IllegalStateException) {
            val options = FirebaseApp.getInstance().options
            FirebaseApp.initializeApp(context, options, SECONDARY_APP_NAME)
        }
        return FirebaseAuth.getInstance(secondaryApp)
    }
}