package com.grit.ideaplugins.jdoclink.lang.lexer

import com.grit.ideaplugins.jdoclink.lang.lexer._JDocLexer
import com.intellij.lexer.FlexAdapter

class JDocLexerAdapter : FlexAdapter(_JDocLexer(null))
