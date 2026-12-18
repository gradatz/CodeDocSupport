package com.grit.ideaplugins.jdoclink.lang

import com.grit.ideaplugins.jdoclink.Icons
import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

object JDocFileType : LanguageFileType(JDocLanguage) {
    override fun getName(): String = "JDoc"
    override fun getDescription(): String = "JDoc link file"
    override fun getDefaultExtension(): String = "jdoc"
    override fun getIcon(): Icon = Icons.JDocLinkActionIcon
}
