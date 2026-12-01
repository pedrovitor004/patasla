package com.example.patasla.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.patasla.R
import com.example.patasla.ui.components.EmptyContent
import com.example.patasla.ui.components.ErrorContent
import com.example.patasla.ui.components.LoadingContent
import com.example.patasla.ui.screens.FavoritesScreen
import com.example.patasla.ui.screens.PetDetailsScreen
import com.example.patasla.ui.screens.PetFormScreen
import com.example.patasla.ui.screens.PetListScreen
import com.example.patasla.ui.viewmodel.LoadState
import com.example.patasla.ui.viewmodel.PetViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val HOME = "home"
private const val FAVORITES = "favorites"
private const val DETAILS = "pet_details"
private const val CREATE = "pet_create"
private const val EDIT = "pet_edit"
private const val PET_ID = "petId"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: PetViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: HOME
    val isMain = route == HOME || route == FAVORITES
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val list by viewModel.list.collectAsStateWithLifecycle()
    val details by viewModel.details.collectAsStateWithLifecycle()
    val submitting by viewModel.submitting.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val onOpen: (Long) -> Unit = { id ->
        nav.navigate("$DETAILS/$id") { launchSingleTop = true }
    }

    LaunchedEffect(nav, viewModel) {
        var snackbarJob: Job? = null
        viewModel.messages.collect { message ->
            if (message.returnAfterSuccess) nav.popBackStack(HOME, inclusive = false)
            snackbarJob?.cancel()
            snackbarJob = launch { snackbar.showSnackbar(message.text, actionLabel = "OK") }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (route) {
                            FAVORITES -> "Favoritos"
                            CREATE -> "Cadastrar animal"
                            "$EDIT/{$PET_ID}" -> "Editar animal"
                            "$DETAILS/{$PET_ID}" -> "Detalhes"
                            else -> "PatasLá"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    if (isMain) {
                        Icon(
                            painterResource(R.drawable.ic_paw), null,
                            Modifier.padding(start = 16.dp, end = 8.dp).size(25.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        IconButton(onClick = { nav.popBackStack() }, enabled = !submitting) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (isMain) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = route == HOME,
                        onClick = { if (route != HOME) nav.popBackStack(HOME, inclusive = false) },
                        icon = { Icon(Icons.Filled.Home, null) },
                        label = { Text("Início") }
                    )
                    NavigationBarItem(
                        selected = route == FAVORITES,
                        onClick = { if (route != FAVORITES) nav.navigate(FAVORITES) { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Favorite, null) },
                        label = { Text("Favoritos") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (route == HOME) {
                ExtendedFloatingActionButton(
                    onClick = { nav.navigate(CREATE) { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text("Cadastrar") },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = HOME,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
        ) {
            composable(HOME) {
                val favoriteIds = remember(favorites) { favorites.mapTo(mutableSetOf()) { it.id } }
                PetListScreen(
                    list, favoriteIds, viewModel::search, viewModel::selectStatus, viewModel::onlyPatasLa,
                    onOpen, viewModel::toggleFavorite, viewModel::reloadList
                )
            }
            composable(FAVORITES) {
                FavoritesScreen(favorites, onOpen, viewModel::toggleFavorite)
            }
            composable("$DETAILS/{$PET_ID}", arguments = listOf(navArgument(PET_ID) { type = NavType.LongType })) {
                val id = requireNotNull(it.arguments?.getLong(PET_ID))
                LaunchedEffect(id) { viewModel.loadDetails(id) }
                PetDetailsScreen(
                    details.result.takeIf { details.id == id } ?: LoadState.Loading,
                    savedPet = favorites.firstOrNull { pet -> pet.id == id },
                    listedPet = (list.result as? LoadState.Ready)?.value?.firstOrNull { pet -> pet.id == id },
                    submitting = submitting,
                    canManage = viewModel::canManage,
                    onRetry = { viewModel.loadDetails(id) },
                    onFavorite = viewModel::toggleFavorite,
                    onEdit = { petId -> nav.navigate("$EDIT/$petId") { launchSingleTop = true } },
                    onDelete = { id -> viewModel.delete(id) }
                )
            }
            composable(CREATE) {
                PetFormScreen(null, submitting, onSave = { viewModel.save(null, it, null) })
            }
            composable("$EDIT/{$PET_ID}", arguments = listOf(navArgument(PET_ID) { type = NavType.LongType })) {
                val id = requireNotNull(it.arguments?.getLong(PET_ID))
                LaunchedEffect(id) {
                    if (details.id != id) viewModel.loadDetails(id)
                }
                when (val result = details.result.takeIf { details.id == id } ?: LoadState.Loading) {
                    LoadState.Loading -> LoadingContent("Carregando cadastro…")
                    is LoadState.Error -> ErrorContent(result.message) { viewModel.loadDetails(id) }
                    is LoadState.Ready -> {
                        val pet = result.value
                        if (viewModel.canManage(pet)) {
                            PetFormScreen(pet, submitting, onSave = { viewModel.save(id, it, pet.category) })
                        } else {
                            EmptyContent("Edição indisponível", "Somente cadastros feitos nesta instalação podem ser alterados.")
                        }
                    }
                }
            }
        }
        BackHandler(enabled = submitting) {}
    }
}
