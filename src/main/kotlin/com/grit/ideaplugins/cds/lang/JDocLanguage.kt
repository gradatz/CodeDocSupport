package com.grit.ideaplugins.cds.lang

import com.intellij.lang.Language

object JDocLanguage : Language("JDoc") {
    private fun readResolve(): Any = JDocLanguage
}
