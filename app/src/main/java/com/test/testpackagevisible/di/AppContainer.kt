package com.test.testpackagevisible.di

import android.content.pm.PackageManager
import com.test.testpackagevisible.data.datasource.InstalledApplicationsDataSource
import com.test.testpackagevisible.data.datasource.QueryIntentActivitiesDataSource
import com.test.testpackagevisible.data.repository.AppRepositoryImpl
import com.test.testpackagevisible.domain.repository.AppRepository
import com.test.testpackagevisible.domain.usecase.GetInstalledAppsUseCase

class AppContainer(
  packageManager: PackageManager
) {
  private val installedApplicationsDataSource: InstalledApplicationsDataSource by lazy {
    InstalledApplicationsDataSource(packageManager)
  }

  private val queryIntentActivitiesDataSource: QueryIntentActivitiesDataSource by lazy {
    QueryIntentActivitiesDataSource(packageManager)
  }

  private val appRepository: AppRepository by lazy {
    AppRepositoryImpl(
      installedApplicationsDataSource,
      queryIntentActivitiesDataSource
    )
  }

  val getInstalledAppsUseCase: GetInstalledAppsUseCase by lazy {
    GetInstalledAppsUseCase(appRepository)
  }
}

