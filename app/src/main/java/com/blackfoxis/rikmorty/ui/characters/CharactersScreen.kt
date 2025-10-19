package com.blackfoxis.rikmorty.ui.characters

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.blackfoxis.rikmorty.CharacterEntity
import com.blackfoxis.rikmorty.NAV.Screen
import com.blackfoxis.rikmorty.data.model.Character
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CharactersScreen(
    viewModel: CharactersViewModel = hiltViewModel(),
    navController: NavController
) {
    val characters by viewModel.characters.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val listState = rememberLazyGridState()

    // --- Первичная загрузка при старте ---
    LaunchedEffect(Unit) {
        if (characters.isEmpty()) {
            viewModel.loadCharactersWithFilters(refresh = true)
        }
    }

    // --- Подгрузка следующей страницы при скролле ---
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex + listState.layoutInfo.visibleItemsInfo.size }
            .collect { lastVisible ->
                if (lastVisible >= characters.size && !isLoading) {
                    viewModel.loadCharactersWithFilters()
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // --- Блок фильтров + поиск ---
        FiltersSection(
            name = viewModel.nameFilter,
            onNameChange = { viewModel.nameFilter = it },
            status = viewModel.statusFilter,
            onStatusChange = { viewModel.statusFilter = it },
            species = viewModel.speciesFilter,
            onSpeciesChange = { viewModel.speciesFilter = it },
            gender = viewModel.genderFilter,
            onGenderChange = { viewModel.genderFilter = it },
            onApply = { viewModel.applyFilters() },
            onClear = { viewModel.clearFilters() }
        )

        // --- Список персонажей с Pull-to-Refresh ---
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = isLoading),
            onRefresh = { viewModel.loadCharactersWithFilters(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (characters.isEmpty() && !isLoading) {
                    Text(
                        text = errorMessage ?: "Нет данных для отображения",
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = listState,
                        contentPadding = PaddingValues(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(characters) { character ->
                            CharacterItem(character) {
                                navController.navigate(Screen.CharacterDetail.createRoute(character.id))
                            }
                        }

                        if (isLoading && characters.isNotEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun CharacterItem(character: CharacterEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = rememberAsyncImagePainter(character.image),
                contentDescription = character.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${character.species} • ${character.status} • ${character.gender}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun FiltersSection(
    name: String,
    onNameChange: (String) -> Unit,
    status: String?,
    onStatusChange: (String?) -> Unit,
    species: String?,
    onSpeciesChange: (String?) -> Unit,
    gender: String?,
    onGenderChange: (String?) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DropdownFilter("Статус", status, listOf("Alive", "Dead", "unknown"), onStatusChange, Modifier.weight(1f))
            DropdownFilter("Вид", species, listOf("Human", "Alien", "unknown"), onSpeciesChange, Modifier.weight(1f))
            DropdownFilter("Пол", gender, listOf("Male", "Female", "unknown"), onGenderChange, Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onClear) { Text("Сбросить") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onApply) { Text("Применить") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownFilter(
    label: String,
    selected: String?,
    options: List<String>,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Любой") },
                onClick = { onSelect(null); expanded = false }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}
