package com.lasajar.lsp

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project


@Service(Service.Level.APP)
@State(name = "LyeSettings", storages = [Storage("lye.xml")])
internal class LyeSettings : SimplePersistentStateComponent<LyeSettings.State>(State()) {
    class State : BaseState() {
        var binaryPath by string()
        var checkForUpdates by property(true)
    }

    companion object {
        fun getInstance(): LyeSettings = service()
    }
}