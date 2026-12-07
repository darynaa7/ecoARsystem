package diploma.project.eco_ar.core.ui.components.textField

import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.validation.ValidationError
import diploma.project.eco_ar.core.ui.modifier.shake
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.getTextFieldColors
import diploma.project.eco_ar.core.ui.theme.interTextStyle
import kotlinx.coroutines.launch

@Composable
fun TextField(
    modifier: Modifier = Modifier,
    text: String,
    onTextChanged: ((String) -> Unit)? = null,
    error: ValidationError? = null,
    maxLines: Int,
    labelText: String? = null,
    leadingIconResId: Int? = null, // Vector icon
    onLeadingIconClick: (() -> Unit)? = null,
    trailingIconResId: Int? = null, // Vector icon
    onTrailingIconClick: (() -> Unit)? = null
) {
    val colorTheme = LocalColorTheme.current

    val coroutineScope = rememberCoroutineScope()

    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    var previousText by remember { mutableStateOf("") }

    var currentError by remember(error) { mutableStateOf(error) }

    LaunchedEffect(Unit) {
        currentError = null
    }

    LaunchedEffect(maxLines, text) {
        if (maxLines > 1) {
            val wasLines = previousText.lines().size
            val nowLines = text.lines().size

            if (nowLines != wasLines) {
                bringIntoViewRequester.bringIntoView()
            }

            previousText = text
        }
    }

    TextField(
        modifier = modifier
            .shake(currentError)
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusEvent { event ->
                if (event.isFocused) {
                    coroutineScope.launch {
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            },
        value = text,
        onValueChange = { onTextChanged?.invoke(it) },
        textStyle = interTextStyle(16.sp, FontWeight.SemiBold),
        enabled = onTextChanged != null,
        maxLines = maxLines,
        singleLine = maxLines == 1,
        isError = currentError != null,
        colors = getTextFieldColors(),
        label = labelText?.let {
            {
                Text(
                    text = it
                )
            }
        },
        supportingText = currentError?.message?.let {
            {
                Text(
                    text = it
                )
            }
        },
        leadingIcon = leadingIconResId?.let {
            {
                Icon(
                    modifier = onLeadingIconClick?.let {
                        Modifier
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = null,
                                indication = ripple(color = colorTheme.colorTextDark),
                                enabled = onTextChanged != null,
                                onClick = onLeadingIconClick
                            )
                    } ?: Modifier,
                    imageVector = ImageVector.vectorResource(it),
                    contentDescription = null
                )
            }
        },
        trailingIcon = trailingIconResId?.let {
            {
                Icon(
                    modifier = onTrailingIconClick?.let {
                        Modifier
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = null,
                                indication = ripple(color = colorTheme.colorTextDark),
                                enabled = onTextChanged != null,
                                onClick = onTrailingIconClick
                            )
                    } ?: Modifier,
                    imageVector = ImageVector.vectorResource(it),
                    contentDescription = null
                )
            }
        }
    )
}

@Composable
fun TextField(
    modifier: Modifier = Modifier,
    text: String,
    onTextChanged: ((String) -> Unit)? = null,
    error: ValidationError? = null,
    labelText: String? = null,
    leadingIconResId: Int? = null, // Vector icon
    onLeadingIconClick: (() -> Unit)? = null,
    trailingIconResId: Int? = null, // Vector icon
    onTrailingIconClick: (() -> Unit)? = null
) {
    TextField(
        modifier = modifier,
        text = text,
        onTextChanged = onTextChanged,
        error = error,
        labelText = labelText,
        maxLines = 1,
        leadingIconResId = leadingIconResId,
        onLeadingIconClick = onLeadingIconClick,
        trailingIconResId = trailingIconResId,
        onTrailingIconClick = onTrailingIconClick
    )
}