package com.grit.ideaplugins.cds.lang.psi

import com.grit.ideaplugins.cds.lang.JDocLanguage
import com.intellij.psi.tree.IElementType
import org.jetbrains.annotations.NonNls

class JDocTokenType(@NonNls debugName: String) : IElementType(debugName, JDocLanguage) {
    override fun toString(): String = "JDocTokenType." + super.toString()
}
