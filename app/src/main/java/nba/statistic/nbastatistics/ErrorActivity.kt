package nba.statistic.nbastatistics

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class ErrorActivity : AppCompatActivity() {
    var button: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_error)

        button = findViewById(R.id.errorBackButton)
    }
    fun errorBackButtonClick(view: View) {
        val intent = Intent(this@ErrorActivity, MainActivity::class.java)
        startActivity(intent)
    }
}