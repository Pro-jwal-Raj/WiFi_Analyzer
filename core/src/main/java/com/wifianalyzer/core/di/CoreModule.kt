package com.wifianalyzer.core.di

import com.wifianalyzer.core.scanner.WifiScanner
import com.wifianalyzer.core.scanner.WifiScannerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {

    @Binds
    @Singleton
    abstract fun bindWifiScanner(impl: WifiScannerImpl): WifiScanner
}
