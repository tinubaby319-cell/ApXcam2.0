package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CameraLens
import com.example.model.CameraRecipe
import com.example.model.FilmFilterRepository
import com.example.ui.components.HighDensityMetricCard
import com.example.ui.components.HighDensityStatusBadge
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
  viewModel: MainViewModel,
  recipes: List<CameraRecipe>,
  modifier: Modifier = Modifier
) {
  var showNewRecipeSheet by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // 1. High Density Header Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(HighDensitySurface)
          .border(1.dp, HighDensityOutline, RoundedCornerShape(24.dp))
          .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(HighDensityPrimary),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.ReceiptLong,
                  contentDescription = "Recipes",
                  tint = Color.White,
                  modifier = Modifier.size(24.dp)
                )
              }
              Column {
                Text(
                  text = "Film Camera Recipes",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold
                )
                Text(
                  text = "${recipes.size} Custom Presets • 1-Tap Load",
                  style = MaterialTheme.typography.bodySmall,
                  color = HighDensityOnSurfaceVariant
                )
              }
            }
            HighDensityStatusBadge(text = "SYNCED", isSuccess = true)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            HighDensityMetricCard(title = "Presets", value = "${recipes.count { it.isPreset }}", modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "Custom", value = "${recipes.count { !it.isPreset }}", modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "Grain Avg", value = "18%", modifier = Modifier.weight(1f))
          }
        }
      }

      // 2. Recipe List
      LazyColumn(
        modifier = Modifier
          .testTag("recipe_list")
          .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(recipes, key = { it.id }) { recipe ->
          val filter = FilmFilterRepository.getFilterById(recipe.filterId)
          Box(
            modifier = Modifier
              .testTag("recipe_card_${recipe.id}")
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(Color.White)
              .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(18.dp))
              .padding(14.dp)
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(12.dp)
                      .clip(CircleShape)
                      .background(filter.accentColor)
                      .border(1.dp, Color.Black.copy(alpha = 0.2f), CircleShape)
                  )
                  Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Button(
                    onClick = {
                      viewModel.applyRecipe(recipe)
                      viewModel.navigateTo(AppScreen.CAMERA)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                    shape = RoundedCornerShape(16),
                    modifier = Modifier.testTag("apply_recipe_${recipe.id}")
                  ) {
                    Text("Apply", style = MaterialTheme.typography.labelSmall)
                  }
                  if (!recipe.isPreset) {
                    IconButton(onClick = { viewModel.deleteRecipe(recipe.id) }) {
                      Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFBA1A1A), modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }

              Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall,
                color = HighDensityOnSurfaceVariant
              )

              // Recipe Telemetry Row
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(HighDensitySurface)
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("Lens: ${recipe.lens.label}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                Text("EV: ${recipe.ev}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                Text("WB: ${recipe.wbKelvin}K", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                Text("Grain: ${recipe.grainPercent}%", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
              }
            }
          }
        }
      }
    }

    // Floating Button to Create New Recipe
    FloatingActionButton(
      onClick = { showNewRecipeSheet = true },
      containerColor = HighDensityPrimary,
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(24.dp)
        .testTag("add_recipe_fab")
    ) {
      Icon(imageVector = Icons.Default.Add, contentDescription = "New Recipe")
    }

    // New Recipe Modal Sheet
    if (showNewRecipeSheet) {
      var newName by remember { mutableStateOf("") }
      var newDesc by remember { mutableStateOf("") }
      var selectedFilterId by remember { mutableStateOf("c_chrome") }

      ModalBottomSheet(
        onDismissRequest = { showNewRecipeSheet = false },
        sheetState = rememberModalBottomSheetState(),
        containerColor = HighDensitySurface
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(text = "CREATE CAMERA RECIPE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Recipe Name (e.g. Kyoto Sunset)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
          )

          OutlinedTextField(
            value = newDesc,
            onValueChange = { newDesc = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
          )

          Button(
            onClick = {
              if (newName.isNotBlank()) {
                val newRecipe = CameraRecipe(
                  id = UUID.randomUUID().toString(),
                  name = newName.trim(),
                  category = "Custom",
                  lens = CameraLens.WIDE,
                  ev = -0.3f,
                  wbKelvin = 5600,
                  filterId = selectedFilterId,
                  filterIntensity = 0.85f,
                  contrast = 15f,
                  highlights = -10f,
                  shadows = 8f,
                  grainPercent = 18,
                  isPreset = false,
                  description = if (newDesc.isNotBlank()) newDesc else "Custom creative camera recipe"
                )
                viewModel.createRecipe(newRecipe)
                showNewRecipeSheet = false
              }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
          ) {
            Text("Save Recipe")
          }
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
