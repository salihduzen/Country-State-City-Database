package com.salih.iptv

import android.app.Application
import com.salih.iptv.data.repository.CredentialsStore
import com.salih.iptv.data.repository.XtreamRepository

class IptvApplication : Application() {

    lateinit var credentialsStore: CredentialsStore
        private set

    lateinit var xtreamRepository: XtreamRepository
        private set

    override fun onCreate() {
        super.onCreate()
        credentialsStore = CredentialsStore(this)
        xtreamRepository = XtreamRepository(
            credentialsStore = credentialsStore,
            useMock = true,
        )
    }
}

val Application.iptvApp: IptvApplication
    get() = this as IptvApplication
