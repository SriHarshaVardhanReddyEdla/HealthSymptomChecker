package s3592561.healthsymptomchecker.harsha


import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import s3592561.healthsymptomchecker.harsha.appscreens.BmiCalculatorScreen
import s3592561.healthsymptomchecker.harsha.appscreens.CheckSymptomsScreen
import s3592561.healthsymptomchecker.harsha.appscreens.HealthInfoScreen
import s3592561.healthsymptomchecker.harsha.appscreens.HealthInfoUiState
import s3592561.healthsymptomchecker.harsha.appscreens.HealthInfoViewModel
import s3592561.healthsymptomchecker.harsha.appscreens.HealthWiseHomeScreen
import s3592561.healthsymptomchecker.harsha.appscreens.MedlinePlusArticleScreen
import s3592561.healthsymptomchecker.harsha.appscreens.MedlinePlusTopic
import s3592561.healthsymptomchecker.harsha.appscreens.ProfileScreen
import s3592561.healthsymptomchecker.harsha.appscreens.Symptom
import s3592561.healthsymptomchecker.harsha.appscreens.SymptomHistoryScreen
import s3592561.healthsymptomchecker.harsha.appscreens.SymptomRecordDraft
import s3592561.healthsymptomchecker.harsha.roomdb.SymptomViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private object HealthRoutes {
    const val Home = "home"
    const val Symptoms = "symptoms"
    const val HealthInfo = "health_info"
    const val Profile = "profile"
    const val CheckSymptoms = "check_symptoms"
    const val BMI = "bmi_screen"
    const val MedlinePlusArticle = "medlineplus_article"
}

class HomeActivity : ComponentActivity() {
    private val symptomViewModel: SymptomViewModel by viewModels()
    private val healthInfoViewModel: HealthInfoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val records = symptomViewModel.records.collectAsState().value
                val healthInfoState = healthInfoViewModel.uiState.collectAsState().value

                HealthNavHost(
                    navController = navController,
                    records = records,
                    onSaveRecord = symptomViewModel::addRecord,
                    onDeleteRecord = symptomViewModel::deleteRecord,
                    onHealthInfoSearch = healthInfoViewModel::search,
                    healthInfoState = healthInfoState,
                    onHealthInfoReset = healthInfoViewModel::resetSearch,
                )
            }
        }
    }
}


@Composable
private fun HealthNavHost(
    navController: NavHostController,
    records: List<SymptomRecordDraft>,
    healthInfoState: HealthInfoUiState,
    onSaveRecord: (SymptomRecordDraft) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onHealthInfoSearch: (String) -> Unit,
    onHealthInfoReset: () -> Unit
) {
    var selectedTopic by remember { mutableStateOf<MedlinePlusTopic?>(null) }

    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = HealthRoutes.Home,
    ) {
        composable(HealthRoutes.Home) {
            HealthWiseHomeScreen(
                symptoms = records.take(4).map { record ->
                    Symptom(
                        name = record.symptoms.joinToString(", "),
                        date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(
                            Date(
                                record.recordedAtMillis
                            )
                        ),
                    )
                },
                onCheckSymptoms = { navController.navigate(HealthRoutes.CheckSymptoms) },
                onProfileClick = { navController.navigate(HealthRoutes.Profile) },
                onHomeClick = { navController.navigateToRoot(HealthRoutes.Home) },
                onSymptomsClick = { navController.navigateToRoot(HealthRoutes.Symptoms) },
                onBMIClick = { navController.navigateToRoot(HealthRoutes.BMI) },
                onHealthInfoClick = { navController.navigateToRoot(HealthRoutes.HealthInfo) },
            )
        }

        composable(HealthRoutes.Symptoms) {
            SymptomHistoryScreen(
                records = records,
                onBack = { navController.navigateToRoot(HealthRoutes.Home) },
                onDeleteRecord = onDeleteRecord,
            )
        }

        composable(HealthRoutes.HealthInfo) {
            HealthInfoScreen(
                state = healthInfoState,
                onSearch = onHealthInfoSearch,
                onBack = { navController.navigateToRoot(HealthRoutes.Home) },
                onReset = onHealthInfoReset,
                onOpenTopic = { topic ->
                    selectedTopic = topic
                    navController.navigate(HealthRoutes.MedlinePlusArticle)
                },
            )
        }

        composable(HealthRoutes.MedlinePlusArticle) {
            selectedTopic?.let { topic ->
                MedlinePlusArticleScreen(
                    topic = topic,
                    onBack = { navController.popBackStack() },
                )
            } ?: DestinationPlaceholder(
                title = "Article unavailable",
                onBack = { navController.popBackStack() },
            )
        }


        composable(HealthRoutes.BMI) {
            BmiCalculatorScreen(onBack = { navController.popBackStack() })
        }

        composable(HealthRoutes.Profile) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    context.startActivity(Intent(context, SignInActivity::class.java))
                    (context as Activity).finish()
                })
        }

        composable(HealthRoutes.CheckSymptoms) {
            CheckSymptomsScreen(
                onBack = { navController.popBackStack() },
                onSave = { record ->
                    onSaveRecord(record)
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
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("$title screen coming next")
        }
    }
}