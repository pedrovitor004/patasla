package com.example.patasla.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.patasla.data.model.Pet
import com.example.patasla.data.model.isPhotoUrl
import com.example.patasla.ui.components.LoadingContent
import com.example.patasla.ui.components.PetPhoto
import com.example.patasla.ui.viewmodel.PetFormInput
import com.example.patasla.util.PetStatus

private val categories = listOf("Cachorro", "Gato", "Coelho", "Ave", "Outros")

@Composable
fun PetFormScreen(
    pet: Pet?,
    submitting: Boolean,
    onSave: (PetFormInput) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable(pet?.id) { mutableStateOf(pet?.name.orEmpty()) }
    var category by rememberSaveable(pet?.id) { mutableStateOf(pet?.category?.name.orEmpty()) }
    var photo by rememberSaveable(pet?.id) { mutableStateOf(pet?.photoUrl.orEmpty()) }
    var statusValue by rememberSaveable(pet?.id) {
        mutableStateOf(if (pet == null) PetStatus.AVAILABLE.apiValue else pet.status)
    }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    val status = PetStatus.fromApi(statusValue)
    val input = PetFormInput(name, category, photo, status)
    val availableCategories = (categories + listOfNotNull(pet?.category?.name))
        .filter { it.isNotBlank() }.distinct()

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 580.dp).fillMaxWidth().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PetPhoto(
                photo.trim().takeIf(::isPhotoUrl), "Prévia da fotografia",
                Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(18.dp))
            )
            FormTextField(
                value = name, onChange = { name = it }, label = "Nome do animal",
                error = input.nameError.takeIf { showErrors }, enabled = !submitting
            )
            FormSelector(
                label = "Categoria", value = category, options = availableCategories,
                error = input.categoryError.takeIf { showErrors }, enabled = !submitting,
                onSelect = { category = it }
            )
            FormTextField(
                value = photo, onChange = { photo = it }, label = "URL da fotografia (HTTPS)",
                error = input.photoError.takeIf { showErrors }, enabled = !submitting,
                keyboardType = KeyboardType.Uri
            )
            FormSelector(
                label = "Situação de adoção", value = status?.label.orEmpty(),
                options = PetStatus.entries.map { it.label }, error = input.statusError.takeIf { showErrors },
                enabled = !submitting,
                onSelect = { label -> statusValue = PetStatus.entries.first { it.label == label }.apiValue }
            )
            if (submitting) {
                LoadingContent("Salvando animal…")
            } else {
                Button(
                    onClick = {
                        showErrors = true
                        if (input.isValid) onSave(input)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Salvar animal") }
            }
        }
    }
}

@Composable
private fun FormTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormSelector(
    label: String,
    value: String,
    options: List<String>,
    error: String?,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = it }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            enabled = enabled,
            readOnly = true,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled).fillMaxWidth(),
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded && enabled) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null
        )
        ExposedDropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
