package de.flowtron.sokoban.ui.screens

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.mikepenz.markdown.m3.Markdown
import de.flowtron.sokoban.R
import de.flowtron.sokoban.ui.ToastHandler

@Composable
fun DocArticle(
    context: Context,
    markdownContent: String,
    language: String,
    navController: NavController,
    toastHandler: ToastHandler,
) {
    val customUriHandler = object : UriHandler {
        override fun openUri(uri: String) {
            if (uri.endsWith(".md")) {
                navController.navigate("help/$language/$uri")
            } else {
                Log.i("DocArticle", "Navigating to external URI: $uri")
                val intent = Intent(Intent.ACTION_VIEW, uri.toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Log.e("DocArticle", "Exception launching browser to [$uri]. \n${e.stackTrace}")
                    toastHandler.showToast(context.getString(R.string.failure_to_launch_browser))
                }
            }
        }
    }

    CompositionLocalProvider(LocalUriHandler provides customUriHandler) {
        Markdown(content = markdownContent)
    }
}


/*
@Preview(showBackground = true)
@Composable
fun DocArticlePreview() {
    // get Asset HELP / "__INTERNAL_PLACEHOLDER_for_FAILSAFE__" // FIXME duplicate magic string
    DocArticle("Lorem ipsum, dolor sit amet …", "de", navController)
}
*/