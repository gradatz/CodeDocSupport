package com.grit.ideaplugins.jdoclink.lang

import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import com.intellij.psi.impl.PsiFileFactoryImpl
import com.intellij.testFramework.LightVirtualFile
import java.nio.charset.StandardCharsets.UTF_8

/** Parse an AutoLinkWrapper's text into a JDocLink PsiFile */
fun parseLink(wrapper: PsiElement): PsiFile? {
    val virtualFile = LightVirtualFile("_", JDocLanguage, wrapper.text)
    virtualFile.charset = UTF_8
    val fileFactory = PsiFileFactoryImpl(PsiManager.getInstance(wrapper.project))
    val psiFile = fileFactory.trySetupPsiForFile(virtualFile, JDocLanguage, false, false)
    return psiFile
}

