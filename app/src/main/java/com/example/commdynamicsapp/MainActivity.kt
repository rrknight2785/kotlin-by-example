package com.example.commdynamicsapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.commdynamics.core.CommunicationDynamicsAnalyzer
import com.example.commdynamics.core.ConversationParser
import com.example.commdynamics.core.ReportFormatter
import com.example.commdynamicsapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val analyzer = CommunicationDynamicsAnalyzer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.analyzeButton.setOnClickListener {
            val events = ConversationParser.parseThread(binding.threadInput.text?.toString().orEmpty())
            binding.resultView.text = if (events.isEmpty()) {
                "No analyzable messages found. Use one message per line in the format 'Speaker: message'."
            } else {
                ReportFormatter.format(analyzer.analyze(events))
            }
        }

        binding.analyzeButton.performClick()
    }
}
