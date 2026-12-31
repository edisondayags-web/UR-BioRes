package com.saltech.urdocs
import com.saltech.urdocs.util.rememberConnectivityState
import com.saltech.urdocs.util.rememberRealConnectivityState

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.lifecycleScope
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import com.saltech.urdocs.data.AuthManager
import com.saltech.urdocs.navigation.Screen
import com.saltech.urdocs.ui.screens.*
import com.saltech.urdocs.ui.theme.UrDocsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    intent?.data?.let { d -> val k = d.pathSegments.getOrNull(1); if (k != null) { if (d.pathSegments[0] == "p") com.saltech.urdocs.ui.screens.JobSocial.pendingJobId = k else if (d.pathSegments[0] == "u") com.saltech.urdocs.ui.screens.JobSocial.pendingProfileUid = k else if (d.pathSegments[0] == "invite") com.saltech.urdocs.ui.screens.JobSocial.pendingInviteCode = k } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) { com.saltech.urdocs.ui.screens.TopViewIntro.splashDone = false; com.saltech.urdocs.ui.screens.TopViewIntro.barOn = false; com.saltech.urdocs.ui.screens.TopViewIntro.active = true; com.saltech.urdocs.ui.screens.showSplashIntro(this) }
        com.saltech.urdocs.ui.screens.Ads.actRef = java.lang.ref.WeakReference(this@MainActivity); com.saltech.urdocs.ui.screens.Ads.init(application)
        intent?.data?.let { d -> val k = d.pathSegments.getOrNull(1); if (k != null) { if (d.pathSegments[0] == "p") com.saltech.urdocs.ui.screens.JobSocial.pendingJobId = k else if (d.pathSegments[0] == "u") com.saltech.urdocs.ui.screens.JobSocial.pendingProfileUid = k else if (d.pathSegments[0] == "invite") com.saltech.urdocs.ui.screens.JobSocial.pendingInviteCode = k } }
        com.google.firebase.auth.FirebaseAuth.getInstance().let { if (it.currentUser == null) it.signInAnonymously() }
        com.google.firebase.auth.FirebaseAuth.getInstance().addAuthStateListener { a -> a.currentUser?.uid?.let { com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().setUserId(it) } }
        com.google.firebase.auth.FirebaseAuth.getInstance().addAuthStateListener { a -> a.currentUser?.uid?.let { id -> val c = com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance(); c.setUserId(id); com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(id).get().addOnSuccessListener { d -> c.setCustomKey("nick", d.getString("nick") ?: "-") } } }
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            val trace = android.util.Log.getStackTraceString(throwable)
            runCatching { com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(throwable) }
            val intent = android.content.Intent(this, CrashActivity::class.java).apply {
                putExtra("error", trace)
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            android.os.Process.killProcess(android.os.Process.myPid())
        }
        val authManager = AuthManager()
        lifecycleScope.launch {
            runCatching { authManager.ensureSignedIn() }
        }
        setContent {
            UrDocsTheme {
                val navController = rememberNavController()
                com.saltech.urdocs.ui.screens.BarNav.go = { route -> navController.navigate(route) }
                var resumeSelfie by remember { mutableStateOf<Bitmap?>(null) }
                var biodataSelfie by remember { mutableStateOf<Bitmap?>(null) }
                val retryKey = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                val isConnected by rememberRealConnectivityState(retryKey.value)
                val acct by rememberAccountState()
                val blk = acct.block
                acct.notice?.let { ModNoticeDialog(it) }

                if (blk != null) {
                    BlockedScreen(blk)
                } else if (isConnected && !com.saltech.urdocs.ui.screens.AdCache.netBlocked) {
                androidx.compose.runtime.SideEffect { com.saltech.urdocs.ui.screens.JobSocial.openPost = { id -> com.saltech.urdocs.ui.screens.JobSocial.pendingJobId = id; navController.navigate(Screen.PostJob.route) } }
                com.saltech.urdocs.ui.screens.AgeGate()
                NavHost(navController = navController, startDestination = Screen.PostJob.route) {
                    composable(Screen.Home.route) {
                        HomeScreen(onNavigate = { route -> if (route == Screen.PostJob.route) { if (!navController.popBackStack(Screen.PostJob.route, false)) navController.navigate(route) } else navController.navigate(route) })
                    }
                    composable(Screen.Resume.route) {
                        ResumeChoiceScreen(
                            onChoose = { choice ->
                                when (choice) {
                                    "traditional" -> navController.navigate(Screen.ResumeTraditional.route)
                                    "ai_html" -> navController.navigate(Screen.HtmlTemplateGallery.route)
                                    "gallery" -> navController.navigate(Screen.ResumeMoreTemplates.route)
                                    else -> navController.navigate(Screen.ResumeChronologicalPicker.route)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.ResumeTraditional.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { TraditionalResumeScreen(
                            processedSelfie = resumeSelfie,
                            onBack = { navController.popBackStack() }
                        ) }
                    }
                    composable(Screen.ResumeChronological.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { ChronologicalResumeScreen() }
                    }
                    composable(Screen.ResumeChronologicalPicker.route) {
                        ChronologicalTemplatePickerScreen(
                            onTemplateSelected = { choice ->
                                when (choice) {
                                    1 -> navController.navigate(Screen.ResumeChronological.route)
                                    2 -> navController.navigate(Screen.ResumeChronological2.route)
                                    else -> navController.navigate(Screen.ResumeChronological3.route)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.ResumeChronological2.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { ChronologicalResumeScreen2() }
                    }
                    composable(Screen.ResumeChronological3.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { ChronologicalResumeScreen3() }
                    }
                    composable(Screen.ResumeMoreTemplates.route) {
                        ResumeTemplateGalleryScreen(
                            onTemplateSelected = { templateName ->
                                if (templateName.endsWith(".html")) {
                                    navController.navigate(Screen.AiTemplate.createRoute(templateName))
                                } else {
                                    navController.navigate(Screen.ResumeTemplateForm.createRoute(templateName))
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.ResumeTemplateGallery.route) {
                        ResumeTemplateGalleryScreen(
                            onTemplateSelected = { templateName ->
                                if (templateName.endsWith(".html")) {
                                    navController.navigate(Screen.AiTemplate.createRoute(templateName))
                                } else {
                                    navController.navigate(Screen.ResumeTemplateForm.createRoute(templateName))
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.HtmlTemplateGallery.route) {
                        com.saltech.urdocs.ui.screens.HtmlTemplateGalleryScreen(
                            onTemplateSelected = { fileName ->
                                navController.navigate(Screen.AiTemplate.createRoute(fileName))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        Screen.AiTemplate.route,
                        arguments = listOf(navArgument("htmlFile") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val htmlFile = backStackEntry.arguments?.getString("htmlFile") ?: ""
                        com.saltech.urdocs.ui.screens.AiTemplateScreen(
                            htmlFileName = htmlFile,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        Screen.ResumeTemplateForm.route,
                        arguments = listOf(navArgument("templateName") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val templateName = backStackEntry.arguments?.getString("templateName") ?: ""
                        com.saltech.urdocs.ui.screens.WithPinchHint { ResumeTemplateFormScreen(
                            templateName = templateName,
                            onBack = { navController.popBackStack() }
                        ) }
                    }
                    composable(Screen.BioData.route) {
                        BiodataChoiceScreen(
                            onChoose = { choice ->
                                when (choice) {
                                    "ph_form" -> navController.navigate(Screen.BioDataPhForm.route)
                                    "more_templates" -> navController.navigate(Screen.BioDataMoreTemplates.route)
                                    else -> navController.navigate(Screen.BioDataStandard.route)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.BioDataStandard.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { BioDataPhFormScreen(
                            processedSelfie = biodataSelfie
                        ) }
                    }
                    composable(Screen.BioDataPhForm.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { BioDataPhFormScreen(
                            processedSelfie = biodataSelfie
                        ) }
                    }
                    composable(Screen.BioDataBlack.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { BioDataV2Screen(
                            isBlack = true,
                            processedSelfie = biodataSelfie
                        ) }
                    }
                    composable(Screen.BioDataBlue.route) {
                        com.saltech.urdocs.ui.screens.WithPinchHint { BioDataV2Screen(
                            isBlack = false,
                            processedSelfie = biodataSelfie
                        ) }
                    }
                    composable(Screen.BioDataMoreTemplates.route) {
                        BioDataMoreTemplatesScreen(
                            onTemplateSelected = { templateName ->
                                navController.navigate(Screen.BioDataTemplateForm.createRoute(templateName))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        Screen.BioDataTemplateForm.route,
                        arguments = listOf(navArgument("templateName") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val templateName = backStackEntry.arguments?.getString("templateName") ?: ""
                        BioDataTemplateFormScreen(
                            templateName = templateName,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.Letters.route) {
                        LettersScreen(
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = Screen.LetterAssistant.route,
                        arguments = listOf(navArgument("letterType") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val typeArg = backStackEntry.arguments?.getString("letterType") ?: "CUSTOM"
                        val letterType = com.saltech.urdocs.model.LetterType.entries.firstOrNull { it.name == typeArg }
                            ?: com.saltech.urdocs.model.LetterType.CUSTOM
                        LetterAssistantScreen(
                            letterType = letterType,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.PostJob.route) {
                        com.saltech.urdocs.ui.screens.JobFeedScreen(
                            onProfile = { navController.navigate(Screen.MyProfile.route) { popUpTo(Screen.PostJob.route); launchSingleTop = true } },
                            onBack = { navController.popBackStack() },
                            onCreate = { navController.navigate("post_job_user") },
                            onChat = { navController.navigate(Screen.Home.route) { launchSingleTop = true; popUpTo(Screen.PostJob.route) } },
                            onPost = { navController.navigate("post_job_user") },
                            onInbox = { navController.navigate("inbox_feed") { popUpTo(Screen.PostJob.route); launchSingleTop = true } }
                        )
                    }
                    composable("post_job_create") {
                        com.saltech.urdocs.ui.screens.PostJobCreateScreen(onBack = { navController.popBackStack() })
                    }
                    composable("post_job_user") {
                        com.saltech.urdocs.ui.screens.PostJobUserScreen(onBack = { navController.popBackStack() }, onLogin = { navController.navigate(Screen.Login.route) })
                    }
                    composable("inbox_feed") {
                        com.saltech.urdocs.ui.screens.InboxScreen(
                            onProfile = { navController.navigate(Screen.MyProfile.route) { popUpTo(Screen.PostJob.route); launchSingleTop = true } },
                            onOpenPost = { id -> com.saltech.urdocs.ui.screens.JobSocial.pendingJobId = id; navController.navigate(Screen.PostJob.route) },
                            onHome = { navController.popBackStack() },
                            onPost = { navController.navigate("post_job_user") },
                            onChat = { navController.navigate(Screen.Home.route) { launchSingleTop = true; popUpTo(Screen.PostJob.route) } }
                        )
                    }
                    composable(Screen.Interview.route) {
                        InterviewScreen(
                            onBack = { navController.popBackStack() },
                            onSelect = { mode -> navController.navigate(Screen.InterviewSession.createRoute(mode)) }
                        )
                    }
                    composable(
                        route = Screen.InterviewSession.route,
                        arguments = listOf(navArgument("mode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val mode = backStackEntry.arguments?.getString("mode") ?: "local_traditional"
                        InterviewSessionScreen(
                            mode = mode,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.JobResearcher.route) {
                        JobResearcherScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            onBack = { navController.popBackStack() },
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable(Screen.MyProfile.route) {
                        com.saltech.urdocs.ui.screens.MyProfileScreen(
                            onBack = { navController.popBackStack() },
                            onLogin = { navController.navigate(Screen.Login.route) },
                            onEditInfo = { navController.navigate(Screen.MyInfo.route) },
                            onOpenPost = { id -> com.saltech.urdocs.ui.screens.JobSocial.pendingJobId = id; navController.navigate(Screen.PostJob.route) },
                            onSettings = { navController.navigate(Screen.Settings.route) },
                            onCreate = { navController.navigate("post_job_user") },
                            onChat = { navController.navigate(Screen.Home.route) { launchSingleTop = true; popUpTo(Screen.PostJob.route) } },
                            onPost = { navController.navigate("post_job_user") },
                            onInbox = { navController.navigate("inbox_feed") { popUpTo(Screen.PostJob.route); launchSingleTop = true } }
                        )
                    }
                    composable(Screen.MyInfo.route) {
                        com.saltech.urdocs.ui.screens.MyInfoScreen(
                            onBack = { navController.popBackStack() },
                            onLogin = { navController.navigate(Screen.Login.route) }
                        )
                    }
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onBack = { navController.popBackStack() },
                            onDone = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.PrivacyPolicy.route) {
                        PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Screen.CommunityGuidelines.route) {
                        com.saltech.urdocs.ui.screens.CommunityGuidelinesScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Screen.TermsConditions.route) {
                        TermsConditionsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Screen.DataPermissions.route) {
                        DataPermissionsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Screen.AboutDeveloper.route) {
                        AboutDeveloperScreen(onBack = { navController.popBackStack() })
                    }
                }
            } else {
                NoInternetScreen(onRetry = { com.saltech.urdocs.ui.screens.AdCache.netFails = 0; com.saltech.urdocs.ui.screens.AdCache.netBlocked = false; retryKey.value++ })
            }
            }
        }
    }
}
