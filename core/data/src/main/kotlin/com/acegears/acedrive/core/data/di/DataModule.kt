package com.acegears.acedrive.core.data.di

import com.acegears.acedrive.core.data.apps.PackageManagerAppCatalog
import com.acegears.acedrive.core.data.device.GpsDrivingStateSource
import com.acegears.acedrive.core.data.device.SystemBatterySource
import com.acegears.acedrive.core.data.settings.DataStoreSettingsRepository
import com.acegears.acedrive.core.domain.apps.AppCatalog
import com.acegears.acedrive.core.domain.device.DeviceBatterySource
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun settingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun appCatalog(impl: PackageManagerAppCatalog): AppCatalog

    @Binds
    @Singleton
    abstract fun drivingStateSource(impl: GpsDrivingStateSource): DrivingStateSource

    @Binds
    @Singleton
    abstract fun batterySource(impl: SystemBatterySource): DeviceBatterySource
}
