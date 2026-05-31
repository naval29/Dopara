package com.naval.dopara.di

// ViewModels will be injected via @HiltViewModel annotation on each ViewModel class.
// No explicit bindings needed here — Hilt discovers them automatically.
// This module exists for future manual ViewModel factory bindings if needed.

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {
    // All ViewModels use @HiltViewModel and @Inject constructor — auto-discovered by Hilt.
    // Add manual bindings here only if a ViewModel needs a custom factory.
}