@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.example.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A highly optimized, reusable editor component that provides a Google Keep-like typing experience.
 * It integrates seamless focus management, automatic smooth scrolling to keep the cursor visible,
 * and standard Android touch gestures.
 */
@Composable
fun KeepLikeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    placeholderStyle: TextStyle = textStyle.copy(color = textStyle.color.copy(alpha = 0.4f)),
    singleLine: Boolean = false,
    autoFocus: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String = ""
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    // Automatically open keyboard with safety delay to ensure view attachment
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            delay(120)
            try {
                focusRequester.requestFocus()
            } catch (e: Exception) {
                // Focus request failed gracefully (e.g., if view is detached)
            }
        }
    }

    // Scroll to cursor dynamically with comfortable margin above the keyboard
    LaunchedEffect(value.selection, layoutResult) {
        val layout = layoutResult ?: return@LaunchedEffect
        val selection = value.selection
        if (selection.collapsed && selection.start <= layout.layoutInput.text.length) {
            val rect = layout.getCursorRect(selection.start)
            // Extra bottom padding to prevent cursor from hugging the keyboard/navigation bar
            val extraPaddingPx = with(density) { 80.dp.toPx() }
            val paddedRect = androidx.compose.ui.geometry.Rect(
                left = rect.left,
                top = rect.top,
                right = rect.right,
                bottom = rect.bottom + extraPaddingPx
            )
            coroutineScope.launch {
                try {
                    bringIntoViewRequester.bringIntoView(paddedRect)
                } catch (e: Exception) {
                    // Ignore transient exceptions if scroll container isn't ready
                }
            }
        }
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        onTextLayout = { layoutResult = it },
        cursorBrush = SolidColor(
            if (textStyle.color != Color.Unspecified && textStyle.color != Color.Transparent) {
                textStyle.color
            } else {
                MaterialTheme.colorScheme.primary
            }
        ),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.text.isEmpty()) {
                    Text(text = placeholder, style = placeholderStyle)
                }
                innerTextField()
            }
        },
        modifier = modifier
            .focusRequester(focusRequester)
            .bringIntoViewRequester(bringIntoViewRequester)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    )
}

/**
 * Creates and remembers a state holder for text fields that synchronizes string-based parent states
 * with the rich selection and cursor features of [TextFieldValue].
 * Uses rememberSaveable to preserve state and cursor positions across configuration changes.
 */
@Composable
fun rememberKeepTextFieldState(
    text: String,
    onTextChange: (String) -> Unit
): MutableState<TextFieldValue> {
    val state = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text = text))
    }

    // Sync external changes (such as Undo/Redo operations)
    LaunchedEffect(text) {
        if (text != state.value.text) {
            state.value = state.value.copy(
                text = text,
                selection = androidx.compose.ui.text.TextRange(text.length)
            )
        }
    }

    return remember {
        object : MutableState<TextFieldValue> {
            override var value: TextFieldValue
                get() = state.value
                set(newValue) {
                    val oldText = state.value.text
                    state.value = newValue
                    if (newValue.text != oldText) {
                        onTextChange(newValue.text)
                    }
                }
            override fun component1(): TextFieldValue = value
            override fun component2(): (TextFieldValue) -> Unit = { value = it }
        }
    }
}
