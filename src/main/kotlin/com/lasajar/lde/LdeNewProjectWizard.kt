package com.lasajar.lde

import com.intellij.ide.util.projectWizard.AbstractNewProjectStep
import com.intellij.ide.fileTemplates.FileTemplateManager
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.ide.wizard.AbstractNewProjectWizardStep
import com.intellij.ide.wizard.GeneratorNewProjectWizard
import com.intellij.ide.wizard.GitNewProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardBaseData.Companion.baseData
import com.intellij.ide.wizard.NewProjectWizardBaseStep
import com.intellij.ide.wizard.NewProjectWizardChainStep.Companion.nextStep
import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.ide.wizard.RootNewProjectWizardStep
import com.intellij.openapi.application.runWriteAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.ui.dsl.builder.Panel
import com.lasajar.icons.LyeIcons
import org.jetbrains.annotations.NonNls

enum class LdeProjectKind(val label: String) {
    APPLICATION("Application"),
    LIBRARY("Library"),
}

class LdeNewProjectWizard : GeneratorNewProjectWizard {
    override val id = "lde"
    override val name = "lde"
    override val icon = LyeIcons.Lde

    override fun createStep(context: WizardContext): NewProjectWizardStep =
        RootNewProjectWizardStep(context)
            .nextStep(::NewProjectWizardBaseStep)
            .nextStep(::GitNewProjectWizardStep)
            .nextStep(::LdeAssetsStep)

    private class LdeAssetsStep(parent: NewProjectWizardStep) : AbstractNewProjectWizardStep(parent) {
        private val kindProperty = propertyGraph.property(LdeProjectKind.APPLICATION)

        override fun setupUI(builder: Panel) {
            builder.row("Type:") {
                segmentedButton(LdeProjectKind.entries) { text = it.label }
                    .bind(kindProperty)
            }
        }

        override fun setupProject(project: Project) {
            val data = baseData ?: return
            val (root, src) = runWriteAction {
                val root = VfsUtil.createDirectories("${data.path}/${data.name}")
                root to VfsUtil.createDirectoryIfMissing(root, "src")
            }

            val template = FileTemplateManager.getInstance(project).getInternalTemplate(NewLdeJsonAction.LDE_TEMPLATE)
            val text = template.getText(mapOf("NAME" to data.name, "IS_APP" to (kindProperty.get() == LdeProjectKind.APPLICATION).toString()))
            runWriteAction {
                VfsUtil.saveText(root.findOrCreateChildData(this, NewLdeJsonAction.LDE_JSON), text)

                val fileName = when (kindProperty.get()) {
                    LdeProjectKind.APPLICATION -> "main.lua"
                    LdeProjectKind.LIBRARY -> "init.lua"
                }
                
                VfsUtil.saveText(src?.findOrCreateChildData(this, fileName) ?: return@runWriteAction, "")
            }
        }
    }
}