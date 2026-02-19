package com.test.testpackagevisible.domain.repository

import com.test.testpackagevisible.AppInfo
import com.test.testpackagevisible.data.datasource.DataSourceType
import com.test.testpackagevisible.domain.model.AppError
import com.test.testpackagevisible.domain.model.Result

interface AppRepository {
  suspend fun getInstalledApps(dataSourceType: DataSourceType = DataSourceType.APPLICATIONS): Result<List<AppInfo>, AppError>
}

