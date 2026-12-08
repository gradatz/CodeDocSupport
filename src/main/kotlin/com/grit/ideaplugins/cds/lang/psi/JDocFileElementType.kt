package com.grit.ideaplugins.cds.lang.psi

import com.grit.ideaplugins.cds.lang.JDocLanguage
import com.intellij.psi.tree.IFileElementType

class JDocFileElementType : IFileElementType("JDocFile", JDocLanguage) {
    companion object {
        @JvmField
        val INSTANCE = JDocFileElementType()
    }
}
