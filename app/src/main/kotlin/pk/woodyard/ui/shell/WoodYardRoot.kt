package pk.woodyard.ui.shell

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pk.woodyard.app.AppContainer
import pk.woodyard.app.AppLanguage
import pk.woodyard.app.Session
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.text.resolve
import pk.woodyard.data.AuthState
import pk.woodyard.ui.auth.CreateAccountScreen
import pk.woodyard.ui.auth.ForgotPasswordScreen
import pk.woodyard.ui.auth.SignInScreen
import pk.woodyard.ui.auth.WelcomeScreen
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.setup.SetupScreen
import pk.woodyard.ui.verify.VerifyInvoiceScreen

/**
 * The top of the app. It decides which of four worlds the user is in: not configured, loading, signed out,
 * or signed in; and it owns the one-time message bar and the language switch, which belong to all of them.
 */
@Composable
fun WoodYardRoot(container: AppContainer) {
    val context = LocalContext.current
    val snackbarHost = remember { SnackbarHostState() }
    var showLanguage by rememberSaveable { mutableStateOf(false) }
    // The signed-in shell shows messages above its own bottom bar; everywhere else the outer scaffold does.
    var shellShowsMessages by remember { mutableStateOf(false) }

    LaunchedEffect(container) {
        container.feedback.messages.collect { message ->
            snackbarHost.showSnackbar(message.resolve(context))
        }
    }

    val changeLanguage = { showLanguage = true }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { if (!shellShowsMessages) SnackbarHost(snackbarHost) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
      Box(modifier = Modifier.fillMaxSize().padding(padding)) {
        val auth = container.auth
        if (auth == null) {
            NotConfiguredScreen()
        } else {
            val authState by auth.state.collectAsStateWithLifecycle()
            LaunchedEffect(authState) {
                if (authState is AuthState.SignedOut) container.closeActiveSession()
            }
            when (val current = authState) {
                AuthState.Loading -> SplashScreen()
                AuthState.SignedOut -> SignedOutHost(onChangeLanguage = changeLanguage)
                is AuthState.SignedIn -> SignedInHost(container, current.uid, snackbarHost, changeLanguage) { shown ->
                    shellShowsMessages = shown
                }
            }
        }
      }
    }

    if (showLanguage) {
        LanguageDialog(
            current = container.preferences.language,
            onSelect = { language -> applyLanguage(context, container, language) },
            onDismiss = { showLanguage = false },
        )
    }
}

/** Saves the language and restarts the screen so every string and the layout direction are rebuilt. */
private fun applyLanguage(context: Context, container: AppContainer, language: AppLanguage) {
    val changed = container.preferences.language != language
    container.preferences.language = language
    if (changed) context.findActivity()?.recreate()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun SignedOutHost(onChangeLanguage: () -> Unit) {
    val controller = rememberNavController()
    val nav = AppNavigator(controller)
    NavHost(navController = controller, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onSignIn = { controller.navigate(Routes.SIGN_IN) },
                onCreateAccount = { controller.navigate(Routes.CREATE_ACCOUNT) },
                onVerifyInvoice = { controller.navigate(Routes.VERIFY) },
                onChangeLanguage = onChangeLanguage,
            )
        }
        composable(Routes.SIGN_IN) {
            SignInScreen(onBack = nav::back, onForgotPassword = { controller.navigate(Routes.FORGOT_PASSWORD) })
        }
        composable(Routes.CREATE_ACCOUNT) { CreateAccountScreen(onBack = nav::back) }
        composable(Routes.FORGOT_PASSWORD) { ForgotPasswordScreen(onBack = nav::back) }
        composable(Routes.VERIFY) { VerifyInvoiceScreen(onBack = nav::back) }
    }
}

@Composable
private fun SignedInHost(
    container: AppContainer,
    uid: String,
    snackbarHost: SnackbarHostState,
    onChangeLanguage: () -> Unit,
    onShellMessages: (Boolean) -> Unit,
) {
    // Opening is idempotent for the same user, so rotation and language changes reuse the running session.
    val session = remember(uid) { container.openSession(uid) }
    val owner = remember(session) { SessionViewModelOwner(session) }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val ledgerState by session.ledger.ledger.collectAsStateWithLifecycle()
        val loaded = ledgerState
        when {
            loaded is QueryState.Loading -> SplashScreen()
            loaded is QueryState.Failure -> YardScreen(title = "") {
                QueryContent(state = loaded, onRetry = session.ledger::retry) { }
            }
            loaded is QueryState.Success && loaded.data.profile == null -> SetupScreen()
            else -> SignedInShell(snackbarHost, onChangeLanguage, onShellMessages)
        }
    }
}

private class SessionViewModelOwner(session: Session) : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = session.viewModelStore
}

@Composable
private fun SignedInShell(
    snackbarHost: SnackbarHostState,
    onChangeLanguage: () -> Unit,
    onShellMessages: (Boolean) -> Unit,
) {
    DisposableEffect(Unit) {
        onShellMessages(true)
        onDispose { onShellMessages(false) }
    }
    val controller = rememberNavController()
    val nav = AppNavigator(controller)
    val backStack by controller.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHost) },
        bottomBar = {
            if (route in Routes.WITH_BOTTOM_BAR) {
                YardBottomNavigation(
                    selectedTab = tabFor(route),
                    onHomeSelected = { nav.openTab(Routes.HOME) },
                    onStockSelected = { nav.openTab(Routes.STOCK) },
                    onPeopleSelected = { nav.openTab(Routes.PEOPLE) },
                    onMoreSelected = { nav.openTab(Routes.MORE) },
                    onAddSelected = nav::newEntryMenu,
                )
            }
        },
    ) { padding ->
        MainNavHost(
            controller = controller,
            onChangeLanguage = onChangeLanguage,
            modifier = Modifier.padding(padding),
        )
    }
}

/** Pages reached from More keep More highlighted. */
private fun tabFor(route: String?): YardTab = when (route) {
    Routes.HOME -> YardTab.HOME
    Routes.STOCK -> YardTab.STOCK
    Routes.PEOPLE -> YardTab.PEOPLE
    else -> YardTab.MORE
}
