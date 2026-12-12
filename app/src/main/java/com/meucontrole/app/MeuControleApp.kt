package com.meucontrole.app

import android.app.Application
import com.meucontrole.app.data.AppDatabase
import com.meucontrole.app.data.FinanceRepository

class MeuControleApp : Application() {
    val repository: FinanceRepository by lazy {
        FinanceRepository(AppDatabase.get(this))
    }
}
