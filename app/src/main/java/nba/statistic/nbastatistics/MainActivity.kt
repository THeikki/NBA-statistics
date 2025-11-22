package nba.statistic.nbastatistics

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    var seasonText: AutoCompleteTextView? = null
    var teamText: AutoCompleteTextView? = null
    var seasonArrowIcon: ImageView? = null
    var teamArrowIcon: ImageView? = null
    var button: Button? = null

    val seasons: Array<String> = arrayOf(
        "2025",
        "2024",
        "2023",
        "2022",
        "2021",
        "2020",
        "2019",
        "2018",
        "2017",
        "2016"
    )
    val teams = arrayOf(
        Team("ATL", "Atlanta Hawks"),
        Team("BOS", "Boston Celtics"),
        Team("BRK", "Brooklyn Nets"),
        Team("CHO", "Charlotte Hornets"),
        Team("CHI", "Chicago Bulls"),
        Team("CLE", "Cleveland Cavaliers"),
        Team("DAL", "Dallas Mavericks"),
        Team("DEN", "Denver Nuggets"),
        Team("DET", "Detroit Pistons"),
        Team("GSW", "Golden State Warriors"),
        Team("IND", "Indiana Pacers"),
        Team("LAC", "Los Angeles Clippers"),
        Team("LAL", "Los Angeles Lakers"),
        Team("MEM", "Memphis Grizzlies"),
        Team("MIA", "Miami Heat"),
        Team("MIL", "Milwaukee Bucks"),
        Team("MIN", "Minnesota Timberwolves"),
        Team("NOP", "New Orleans Pelicans"),
        Team("NYK", "New York Knicks"),
        Team("OKC", "Oklahoma City Thunder"),
        Team("ORL", "Orlando Magic"),
        Team("PHI", "Philadelphia 76ers"),
        Team("PHO", "Phoenix Suns"),
        Team("POR", "Portland Trail Blazers"),
        Team("SAC", "Sacramento Kings"),
        Team("SAS", "San Antonio Spurs"),
        Team("TOR", "Toronto Raptors"),
        Team("UTA", "Utah Jazz"),
        Team("WAS", "Washington Wizards")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        seasonText = findViewById(R.id.season)
        teamText = findViewById(R.id.team)
        seasonArrowIcon = findViewById(R.id.season_arrow_icon)
        teamArrowIcon = findViewById(R.id.team_arrow_icon)
        button = findViewById(R.id.buttonFetch)

        val adapter: ArrayAdapter<String> =
            ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, seasons)
        seasonText?.setAdapter(adapter)
        seasonText?.isEnabled = false
        seasonArrowIcon?.setOnClickListener { seasonText?.showDropDown() }

        val adapter2: ArrayAdapter<String> =
            ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, teams.map { team -> team.name})
        teamText?.setAdapter(adapter2)
        teamText?.isEnabled = false
        teamArrowIcon?.setOnClickListener { teamText?.showDropDown() }
    }

    fun buttonClick(view: View) {
        val selectedTeamName = teamText?.getText().toString()
        val querySeasonString: String = seasonText?.getText().toString()

        if (TextUtils.isEmpty(querySeasonString)) {
            Toast.makeText(this, "Kausi-kenttä ei voi olla tyhjä", Toast.LENGTH_SHORT).show()
            return
        }
        if (TextUtils.isEmpty(selectedTeamName)) {
            Toast.makeText(this, "Joukkue-kenttä ei voi olla tyhjä", Toast.LENGTH_SHORT).show()
            return
        }

        val queryTeamString: String? = getApiQueryTeamAbbreviation(selectedTeamName)
        val teamWholeName: String? = getTeamWholeName(selectedTeamName)
        val bundle = Bundle()
        bundle.putString("season", querySeasonString)
        bundle.putString("team", queryTeamString)
        bundle.putString("teamName", teamWholeName)

        val intent = Intent(this@MainActivity, StatisticsActivity::class.java)
        intent.putExtras(bundle)
        startActivity(intent)
    }

    fun getApiQueryTeamAbbreviation(name: String): String? {
        val team = teams.find { team -> team.name == name }
        return team?.abbreviation
    }

    fun getTeamWholeName(name: String): String? {
        val team = teams.find { team -> team.name == name }
        return team?.name
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        Toast.makeText(this, R.string.developer, Toast.LENGTH_SHORT).show()
        return true
    }
}

data class Team(
    val abbreviation: String,
    val name: String
)