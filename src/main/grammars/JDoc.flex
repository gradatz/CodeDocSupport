package com.grit.ideaplugins.jdoclink.lang.lexer;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;
import com.grit.ideaplugins.jdoclink.lang.psi.JDocTypes;
import com.intellij.psi.TokenType;

%%

%class _JDocLexer
%implements FlexLexer
%unicode
%function advance
%type IElementType
%eof{  return;
%eof}

WHITE_SPACE=[\ \n\t\f]
IDENTIFIER=([:jletter:] | [:digit:]) ([:jletterdigit:] | "-" | "$" | "_")*

%%

<YYINITIAL> {
  {WHITE_SPACE}+              { return TokenType.WHITE_SPACE; }

  "jdoc://"                   { return JDocTypes.SCHEME; }
  "..."                       { return JDocTypes.WILDCARD; }
  "<"                         { return JDocTypes.LT; }
  ">"                         { return JDocTypes.GT; }
  "["                         { return JDocTypes.LBRACKET; }
  "]"                         { return JDocTypes.RBRACKET; }
  "/"                         { return JDocTypes.SLASH; }
  "#"                         { return JDocTypes.HASH; }
  "("                         { return JDocTypes.LPAREN; }
  ")"                         { return JDocTypes.RPAREN; }
  ","                         { return JDocTypes.COMMA; }
  "."                         { return JDocTypes.DOT; }
  ":"                         { return JDocTypes.COLON; }
  "~"                         { return JDocTypes.TILDE; }

  {IDENTIFIER}                { return JDocTypes.IDENTIFIER; }
}

[^] { return TokenType.BAD_CHARACTER; }
