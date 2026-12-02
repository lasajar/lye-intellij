package com.lasajar.lsp

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.ui.dsl.builder.*

internal class LyeConfigurable : BoundConfigurable("Lye") {
    private val state get() = LyeSettings.getInstance().state

    override fun createPanel() = panel {
        row("Lye binary:") {
            textFieldWithBrowseButton(FileChooserDescriptorFactory.createSingleFileDescriptor())
                .align(AlignX.FILL)
                .comment("Leave empty to download lye automatically")
                .bindText({ state.binaryPath.orEmpty() }, { state.binaryPath = it.ifBlank { null } })
        }
        row {
            checkBox("Check for updates").bindSelected(state::checkForUpdates)
        }
    }
}
