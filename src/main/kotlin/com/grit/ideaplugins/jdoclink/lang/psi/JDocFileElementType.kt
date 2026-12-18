package com.grit.ideaplugins.jdoclink.lang.psi

import com.grit.ideaplugins.jdoclink.lang.JDocLanguage
import com.intellij.psi.tree.IFileElementType

class JDocFileElementType : IFileElementType("JDocFile", JDocLanguage) {
    companion object {
        @JvmField
        val INSTANCE = JDocFileElementType()
    }
}
