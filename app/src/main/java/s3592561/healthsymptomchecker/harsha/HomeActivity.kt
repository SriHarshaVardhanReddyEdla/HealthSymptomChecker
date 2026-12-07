package s3592561.healthsymptomchecker.harsha


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import s3592561.healthsymptomchecker.harsha.appscreens.CheckSymptomsScreen
import s3592561.healthsymptomchecker.harsha.appscreens.HealthInfoScreen
import s3592561.healthsymptomchecker.harsha.appscreens.HealthWiseHomeScreen
import s3592561.healthsymptomchecker.harsha.appscreens.Symptom
import s3592561.healthsymptomchecker.harsha.appscreens.SymptomHistoryScreen
import s3592561.healthsymptomchecker.harsha.appscreens.SymptomRecordDraft
import s3592561.healthsymptomchecker.harsha.appscreens.sampleSymptoms


private object HealthRoutes {
    const val Home = "home"
    const val Symptoms = "symptoms"
    const val HealthInfo = "health_info"
    const val Profile = "profile"
    const val CheckSymptoms = "check_symptoms"
}

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                HealthNavHost(navController)
            }
        }
    }
}

@Composable
private fun HealthNavHost(navController: NavHostController) {
    val savedRecords = remember { mutableStateListOf<SymptomRecordDraft>() }
    NavHost(
        navController = navController,
        startDestination = HealthRoutes.Home,
    ) {
        composable(HealthRoutes.Home) {
            HealthWiseHomeScreen(
                symptoms = if (savedRecords.isEmpty()) sampleSymptoms else savedRecords.reversed().map { record ->
                    Symptom(record.symptoms.joinToString(", "), "Today")
                },
                onCheckSymptoms = { navController.navigate(HealthRoutes.CheckSymptoms) },
                onProfileClick = { navController.navigate(HealthRoutes.Profile) },
                onHomeClick = { navController.navigateToRoot(HealthRoutes.Home) },
                onSymptomsClick = { navController.navigateToRoot(HealthRoutes.Symptoms) },
                onHealthInfoClick = { navController.navigateToRoot(HealthRoutes.HealthInfo) },
            )
        }

        composable(HealthRoutes.Symptoms) {
            SymptomHistoryScreen(
                records = savedRecords,
                onBack = { navController.navigateToRoot(HealthRoutes.Home) },
            )
        }

        composable(HealthRoutes.HealthInfo) {
            HealthInfoScreen(
                onBack = { navController.navigateToRoot(HealthRoutes.Home) },
            )
        }

        composable(HealthRoutes.Profile) {
            DestinationPlaceholder(
                title = "Profile",
                onBack = { navController.popBackStack() },
            )
        }

        composable(HealthRoutes.CheckSymptoms) {
            CheckSymptomsScreen(
                onBack = { navController.popBackStack() },
                onSave = { record ->
                    savedRecords.add(record)
                    navController.popBackStack()
                },
            )
        }
    }
}

private fun NavHostController.navigateToRoot(route: String) {
    navigate(route) {
        popUpTo(HealthRoutes.Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DestinationPlaceholder(title: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("$title screen coming next")
        }
    }
}