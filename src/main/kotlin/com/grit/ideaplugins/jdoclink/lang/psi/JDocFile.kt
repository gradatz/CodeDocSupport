package com.grit.ideaplugins.jdoclink.lang.psi

import com.grit.ideaplugins.jdoclink.lang.JDocFileType
import com.grit.ideaplugins.jdoclink.lang.JDocLanguage
import com.intellij.extapi.psi.PsiFileBase
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.FileViewProvider

class JDocFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, JDocLanguage) {
    override fun getFileType(): FileType = JDocFileType
    override fun toString(): String = "JDoc File"
}
