package de.flowtron.sokoban.ui.screens

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.model.MarkdownPadding
import de.flowtron.sokoban.R
import de.flowtron.sokoban.ui.ToastHandler

@Composable
fun DocArticle(
    markdownContent: String,
    language: String,
    navController: NavController,
    toastHandler: ToastHandler,
) {
    val context = LocalContext.current
    val messageFailure = stringResource(R.string.failure_to_launch_browser)
    val customUriHandler = object : UriHandler {
        override fun openUri(uri: String): Unit {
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
                    toastHandler.showToast(messageFailure) //context.getString(R.string.failure_to_launch_browser))
                }
            }
        }
    }

    CompositionLocalProvider(LocalUriHandler provides customUriHandler) {
        Markdown(
            content = markdownContent,
            modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 0.dp)
        )
    }
}


/**/
@Preview(showBackground = true)
@Composable
fun DocArticlePreview() {
    // get Asset HELP / "__INTERNAL_PLACEHOLDER_for_FAILSAFE__" // FIXME duplicate magic string
    //DocArticle("Lorem ipsum, dolor sit amet …", "de", navController)
    val navController = rememberNavController() // this is just a QUICK FIX
    // TODO decouple composable and navController – instead pass in lambdas for specifics
    DocArticle(previewArticle(), "de", navController, toastHandler = ToastHandler(LocalContext.current))
}

private fun previewArticle() : String = """
    Lorem ipsum, dolor sit amet …
    
    # Sokoban

    Der [wikipedia Eintrag ***Sokoban***](https://de.wikipedia.org/wiki/Sokoban) ist ein guter Einstieg ins Thema und Quelle von Ressourcen.

    Wir vermitteln hier das minimal notwendige Wissen.

    ## Ablauf

    Du bist eine Lagerfachkraft. Du schiebst Kisten an Orte.

    Jedes Puzzle besteht aus dem Inneren eines Lagers, mit einer Anzahl von Lagerungszielen. Es muss genügend Kisten geben, um die Ziele zu füllen.

    Du kannst Dich soviel bewegen und Kisten schieben wie Du willst, am Ende zählen aber die geringsten Schübe und danach geringsten Schritte, im Vergleich, als Siegkriterien.

    ### Steuerung

    A) Der Schubser lässt sich durch wischen im Spielbereich steuern, wenn man den Finger nach der ersten Wischbewegung hält bewegt sich der Schubser weiter. 
    
    B) Die Lagerfachkraft wird per Finger-Wisch-Bewegung gesteuert, wenn man den Finger hält wird die Richtung beibehalten.

    NICHT AM ENDE … Es ist geplant auch Knöpfe zum steuern zu bieten, 
    die UI muß dafür aber noch erheblich umgebaut werden. 
    Wirklich .. noch nicht am Ende.
    Siehst Du … kannst Du scrollen?
    
    # Sokoban

    Der [wikipedia Eintrag ***Sokoban***](https://de.wikipedia.org/wiki/Sokoban) ist ein guter Einstieg ins Thema und Quelle von Ressourcen.

    Wir vermitteln hier das minimal notwendige Wissen.

    ## Ablauf

    Du bist eine Lagerfachkraft. Du schiebst Kisten an Orte.

    Jedes Puzzle besteht aus dem Inneren eines Lagers, mit einer Anzahl von Lagerungszielen. Es muss genügend Kisten geben, um die Ziele zu füllen.

    Du kannst Dich soviel bewegen und Kisten schieben wie Du willst, am Ende zählen aber die geringsten Schübe und danach geringsten Schritte, im Vergleich, als Siegkriterien.

    ### Steuerung

    A) Der Schubser lässt sich durch wischen im Spielbereich steuern, wenn man den Finger nach der ersten Wischbewegung hält bewegt sich der Schubser weiter. 
    
    B) Die Lagerfachkraft wird per Finger-Wisch-Bewegung gesteuert, wenn man den Finger hält wird die Richtung beibehalten.

    Es ist geplant auch Knöpfe zum steuern zu bieten, die UI muß dafür aber noch erheblich umgebaut werden.
""".trimIndent()

/**/