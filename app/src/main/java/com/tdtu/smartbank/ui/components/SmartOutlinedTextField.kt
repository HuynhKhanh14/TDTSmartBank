package com.tdtu.smartbank.ui.components

import android.content.Context
import android.graphics.Typeface
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Material-3 styled wrapper around native Android [EditText] so Vietnamese IME
 * keyboards (Gboard Telex, Laban Key, Samsung Keyboard) can compose diacritics
 * cleanly without Compose BasicTextField composing-span glitches.
 */
@Composable
fun SmartOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelText: String? = null,
    placeholderText: String? = null,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var isFocused by remember { mutableStateOf(false) }
    var editTextRef by remember { mutableStateOf<EditText?>(null) }
    val interactionSource = remember { MutableInteractionSource() }

    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val labelColor = if (isFocused) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textColorArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val hintColorArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .background(surfaceColor, RoundedCornerShape(10.dp))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                editTextRef?.let { et ->
                    et.requestFocus()
                    val imm = et.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT)
                }
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (!labelText.isNullOrBlank()) {
            Text(
                text = labelText,
                fontSize = 11.sp,
                color = labelColor,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                EditText(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    background = null
                    setPadding(0, 2, 0, 2)
                    textSize = 15f
                    setTextColor(textColorArgb)
                    setHintTextColor(hintColorArgb)
                    hint = placeholderText ?: ""
                    isSingleLine = singleLine
                    maxLines = if (singleLine) 1 else 4
                    gravity = if (singleLine) {
                        Gravity.CENTER_VERTICAL or Gravity.START
                    } else {
                        Gravity.TOP or Gravity.START
                    }
                    imeOptions = EditorInfo.IME_FLAG_NO_EXTRACT_UI or EditorInfo.IME_ACTION_DONE

                    if (isPassword) {
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        transformationMethod = PasswordTransformationMethod.getInstance()
                        typeface = Typeface.DEFAULT
                    } else {
                        inputType = when (keyboardType) {
                            KeyboardType.Email ->
                                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                            KeyboardType.Phone ->
                                InputType.TYPE_CLASS_PHONE
                            KeyboardType.Number ->
                                InputType.TYPE_CLASS_NUMBER
                            KeyboardType.Decimal ->
                                InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                            else -> {
                                val base = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                                if (singleLine) base else base or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                            }
                        }
                    }

                    tag = "syncing"
                    setText(value)
                    setSelection(value.length)
                    tag = null

                    setOnFocusChangeListener { _, focused ->
                        isFocused = focused
                    }

                    addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                        override fun afterTextChanged(s: Editable?) {
                            if (tag == "syncing") return
                            val next = s?.toString() ?: ""
                            currentOnValueChange(next)
                        }
                    })
                }.also { editTextRef = it }
            },
            update = { editText ->
                editText.setTextColor(textColorArgb)
                editText.setHintTextColor(hintColorArgb)
                val targetHint = placeholderText ?: ""
                if (editText.hint?.toString() != targetHint) {
                    editText.hint = targetHint
                }
                if (editText.text.toString() != value) {
                    editText.tag = "syncing"
                    editText.setText(value)
                    editText.setSelection(value.length)
                    editText.tag = null
                }
            }
        )
    }
}
