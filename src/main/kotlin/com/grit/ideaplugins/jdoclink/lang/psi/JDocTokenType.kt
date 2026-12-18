package com.grit.ideaplugins.jdoclink.lang.psi

import com.grit.ideaplugins.jdoclink.lang.JDocLanguage
import com.intellij.psi.tree.IElementType
import org.jetbrains.annotations.NonNls

class JDocTokenType(@NonNls debugName: String) : IElementType(debugName, JDocLanguage) {
    override fun toString(): String = "JDocTokenType." + super.toString()
}
