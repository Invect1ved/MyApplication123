package com.example.myapplication123

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val person = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("PERSON", Person::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("PERSON")
        }

        findViewById<ImageView>(R.id.ivPhoto)
            .setImageResource(person?.photoRes ?: R.drawable.avatar_default)
        findViewById<TextView>(R.id.tvName).text = person?.name ?: "Неизвестно"
        findViewById<TextView>(R.id.tvAge).text = "Возраст: ${person?.age ?: 0}"
        findViewById<TextView>(R.id.tvProfession).text = "Профессия: ${person?.profession ?: "-"}"
        findViewById<TextView>(R.id.tvBio).text = person?.bio ?: "Нет описания"

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
