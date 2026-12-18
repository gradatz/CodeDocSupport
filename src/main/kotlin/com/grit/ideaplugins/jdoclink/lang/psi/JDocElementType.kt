package com.grit.ideaplugins.jdoclink.lang.psi

import com.grit.ideaplugins.jdoclink.lang.JDocLanguage
import com.intellij.psi.tree.IElementType
import org.jetbrains.annotations.NonNls

class JDocElementType(@NonNls debugName: String) : IElementType(debugName, JDocLanguage)
