package nba.statistic.nbastatistics

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import java.lang.reflect.Type

class StatisticsActivity : AppCompatActivity() {
    var seasonText: TextView? = null
    var playerName: TextView? = null
    var playerAge: TextView? = null
    var playerTeam: TextView? = null
    var position: TextView? = null
    var games: TextView? = null
    var offensiveRb: TextView? = null
    var defensiveRb: TextView? = null
    var personalFouls: TextView? = null
    var assists: TextView? = null
    var steals: TextView? = null
    var blocks: TextView? = null
    var turnovers: TextView? = null
    var points: TextView? = null
    var button: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_statistics)

        seasonText = findViewById(R.id.seasonText)
        playerName = findViewById(R.id.playerNameText)
        playerAge = findViewById(R.id.playerAgeText)
        playerTeam = findViewById(R.id.playerTeamText)
        position = findViewById(R.id.positionText)
        games = findViewById(R.id.gamesText)
        offensiveRb = findViewById(R.id.offensiveRbText)
        defensiveRb = findViewById(R.id.defensiveRbText)
        personalFouls = findViewById(R.id.personalFoulsText)
        assists = findViewById(R.id.assistsText)
        steals = findViewById(R.id.stealsText)
        blocks = findViewById(R.id.blocksText)
        turnovers = findViewById(R.id.turnoversText)
        points = findViewById(R.id.pointsText)
        button = findViewById(R.id.backButton)

        val bundle = intent.extras

        if (bundle != null) {
            val season = bundle.getString("season")
            val team = bundle.getString("team")
            val teamName = bundle.getString("teamName")
            runBlocking {
                val response = fetchSeasonStatistics(season, team).await()
                val statistics = mapStatisticsData(response)

                if (!statistics.isEmpty()) {
                    val playerWithMostPoints = getPlayerWithMostPoints(statistics)

                    seasonText?.text = season
                    playerName?.text = playerWithMostPoints.playerName
                    playerAge?.text = playerWithMostPoints.age
                    playerTeam?.text = teamName
                    position?.text = playerWithMostPoints.position
                    games?.text = playerWithMostPoints.games
                    offensiveRb?.text = playerWithMostPoints.offensiveRb
                    defensiveRb?.text = playerWithMostPoints.defensiveRb
                    assists?.text = playerWithMostPoints.assists
                    steals?.text = playerWithMostPoints.steals
                    blocks?.text = playerWithMostPoints.blocks
                    turnovers?.text = playerWithMostPoints.turnovers
                    personalFouls?.text = playerWithMostPoints.personalFouls
                    points?.text = playerWithMostPoints.points
                }
                else {
                    val intent = Intent(this@StatisticsActivity, ErrorActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }

    fun backButtonClick(view: View) {
        val intent = Intent(this@StatisticsActivity, MainActivity::class.java)
        startActivity(intent)
    }
}

@OptIn(DelicateCoroutinesApi::class)
fun fetchSeasonStatistics(season: String?, team: String?): Deferred<String> = GlobalScope.async {
    val apiUrl = "https://api.server.nbaapi.com/api/playertotals?season=$season&team=$team&page=1&pageSize=35&isPlayoff=False"
    val client = OkHttpClient()
    val request = Request.Builder()
        .url(apiUrl)
        .build()
    var result = ""
    try {
        val response = client.newCall(request).execute()
        if (response.isSuccessful) {
            result =  response.body?.string() ?: ""
        }
    } catch (error: Exception) {
        println("Tilastojen haku epäonnistui: $error")
    }
    return@async result
}

fun mapStatisticsData(responseString: String): MutableList<Statistics> {
    val statistics = mutableListOf<Statistics>()
    val gson = Gson()

    val element: JsonElement = gson.fromJson(responseString, JsonElement::class.java)
    val obj = element.getAsJsonObject()
    val data = obj.getAsJsonArray("data")
    val statisticsListType: Type? = object : TypeToken<MutableList<StatisticsDto>>() {}.getType()
    val playerList: MutableList<StatisticsDto> = gson.fromJson(data, statisticsListType)

    for (player in playerList) {
        statistics.add(Statistics(
            playerName = player.playerName,
            age = player.age.toString(),
            team = player.team,
            position = getPlayerPositionFromAbbreviation(player.position),
            games = player.games.toString(),
            offensiveRb = player.offensiveRb.toString(),
            defensiveRb = player.defensiveRb.toString(),
            assists = player.assists.toString(),
            steals = player.steals.toString(),
            blocks = player.blocks.toString(),
            turnovers = player.turnovers.toString(),
            personalFouls = player.personalFouls.toString(),
            points = player.points.toString(),
        ))
    }
    return statistics
}

fun getPlayerWithMostPoints(statistics: List<Statistics>): Statistics {
    val playerWithMostPoints = statistics.reduce{
            acc, next ->
        return if (acc.points < next.points) next
        else acc
    }
    return playerWithMostPoints
}

fun getPlayerPositionFromAbbreviation(positionAbbreviation: String): String {
    val name = when(positionAbbreviation) {
        "PG" -> "Pelintekijä"
        "SG" -> "Heittävä takamies"
        "SF" -> "Pieni laitahyökkääjä"
        "PF" -> "Iso laitahyökkääjä"
        "C" -> "Sentteri"
        else -> ""
    }
    return name
}

data class Statistics(
    val playerName: String,
    val age: String,
    val team: String,
    val position: String,
    val games: String,
    val offensiveRb: String,
    val defensiveRb: String,
    val assists: String,
    val steals: String,
    val blocks: String,
    val turnovers: String,
    val personalFouls: String,
    val points: String,
)

data class StatisticsDto(
    val playerId: String,
    val playerName: String,
    val position:String,
    val age: Int,
    val games: Int,
    val gamesStarted: Int,
    val minutesPg: Int,
    val fieldGoals: Int,
    val fieldAttempts: Int,
    val fieldPercent: Float,
    val threeFg: Int,
    val threeAttempts: Int,
    val threePercent: Float,
    val twoFg: Int,
    val twoAttempts: Int,
    val twoPercent: Float,
    val effectFgPercent: Float,
    val ft: Int,
    val ftAttempts: Int,
    val ftPercent: Float,
    val offensiveRb: Int,
    val defensiveRb: Int,
    val totalRb: Int,
    val assists: Int,
    val steals: Int,
    val blocks: Int,
    val turnovers: Int,
    val personalFouls: Int,
    val points: Int,
    val team:String,
    val season: Int,
    val isPlayoff: Boolean
)