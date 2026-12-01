package io.github.hlaolil.greekparadigms

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalEightCase = staticCompositionLocalOf { false }

/** A form's parsing in the user's chosen case terminology; a vocabulary word's gloss as is. */
@Composable
fun Form.label(): String = if (isVocab) parse else Terms.parse(parse, LocalEightCase.current)
