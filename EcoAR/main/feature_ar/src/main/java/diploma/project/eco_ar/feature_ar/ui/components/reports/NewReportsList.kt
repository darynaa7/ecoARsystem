package diploma.project.eco_ar.feature_ar.ui.components.reports

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import diploma.project.eco_ar.core.R
import diploma.project.eco_ar.core.domain.validation.ValidationError
import diploma.project.eco_ar.core.ui.components.textField.TextField

@Composable
fun NewReportsList(
    modifier: Modifier = Modifier,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<ValidationError?>(null) }

    TextField(
        modifier = modifier.padding(vertical = 6.dp),
        text = name,
        onTextChanged = { name = it },
        error = error,
        labelText = "Назва списку",
        trailingIconResId = R.drawable.icon_add,
        onTrailingIconClick = {
            if (name.isNotBlank()) {
                error = null
                onCreate(name)
            } else {
                error = ValidationError("Назва не може бути порожньою")
            }
        }
    )
}