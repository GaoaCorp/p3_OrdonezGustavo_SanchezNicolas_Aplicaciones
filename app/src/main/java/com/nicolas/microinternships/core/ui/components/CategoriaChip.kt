package com.nicolas.microinternships.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nicolas.microinternships.core.domain.model.Categoria
import com.nicolas.microinternships.core.ui.theme.CatDiseno
import com.nicolas.microinternships.core.ui.theme.CatEdicion
import com.nicolas.microinternships.core.ui.theme.CatInvestigacion
import com.nicolas.microinternships.core.ui.theme.CatMarketing
import com.nicolas.microinternships.core.ui.theme.CatOtro
import com.nicolas.microinternships.core.ui.theme.CatProgramacion
import com.nicolas.microinternships.core.ui.theme.CatRedaccion
import com.nicolas.microinternships.core.ui.theme.CatTutoria

fun Categoria.color(): Color = when (this) {
    Categoria.DISENO -> CatDiseno
    Categoria.PROGRAMACION -> CatProgramacion
    Categoria.MARKETING -> CatMarketing
    Categoria.REDACCION -> CatRedaccion
    Categoria.TUTORIA -> CatTutoria
    Categoria.EDICION -> CatEdicion
    Categoria.INVESTIGACION -> CatInvestigacion
    Categoria.OTRO -> CatOtro
}

@Composable
fun CategoriaChip(
    categoria: Categoria,
    modifier: Modifier = Modifier
) {
    val color = categoria.color()
    Text(
        text = "${categoria.emoji} ${categoria.label}",
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(PaddingValues(horizontal = 10.dp, vertical = 4.dp))
    )
}
