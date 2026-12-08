package com.grit.ideaplugins.cds.lang.psi

import com.grit.ideaplugins.cds.lang.JDocLanguage
import com.intellij.psi.tree.IElementType
import org.jetbrains.annotations.NonNls

class JDocElementType(@NonNls debugName: String) : IElementType(debugName, JDocLanguage)
