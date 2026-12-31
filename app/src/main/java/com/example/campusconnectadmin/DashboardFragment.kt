package com.example.campusconnectadmin

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.campusconnectadmin.model.FirebaseRepository
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class DashboardFragment : Fragment() {

    private lateinit var barChart: BarChart

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        val txtUsers = view.findViewById<TextView>(R.id.txtUsers)
        val txtSkills = view.findViewById<TextView>(R.id.txtSkills)
        val txtEvents = view.findViewById<TextView>(R.id.txtEvents)
        val txtIdeas = view.findViewById<TextView>(R.id.txtIdeas)
        barChart = view.findViewById(R.id.barChart)

        setupChart()

        val db = FirebaseRepository.getDatabase().reference

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                val usersCount = snapshot.child("Users").childrenCount
                val skillsCount = snapshot.child("Skills").childrenCount
                val eventsCount = snapshot.child("Events").childrenCount

                var pendingIdeasCount = 0
                val ideasSnapshot = snapshot.child("Ideas")
                for (idea in ideasSnapshot.children) {
                    if (idea.child("status").value == "pending") {
                        pendingIdeasCount++
                    }
                }

                txtUsers.text = usersCount.toString()
                txtSkills.text = skillsCount.toString()
                txtEvents.text = eventsCount.toString()
                txtIdeas.text = pendingIdeasCount.toString()

                updateChartData(
                    usersCount.toFloat(),
                    skillsCount.toFloat(),
                    eventsCount.toFloat(),
                    pendingIdeasCount.toFloat()
                )
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        return view
    }

    private fun setupChart() {
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.setDrawBarShadow(false)
        barChart.setDrawValueAboveBar(true)
        barChart.setPinchZoom(false)
        barChart.setScaleEnabled(false)

        val xAxis = barChart.xAxis
        xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Users", "Skills", "Events", "Pend. Ideas"))

        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
    }

    private fun updateChartData(users: Float, skills: Float, events: Float, ideas: Float) {
        val entries = ArrayList<BarEntry>()
        entries.add(BarEntry(0f, users))
        entries.add(BarEntry(1f, skills))
        entries.add(BarEntry(2f, events))
        entries.add(BarEntry(3f, ideas))

        val dataSet = BarDataSet(entries, "Campus Metrics")
        dataSet.colors = listOf(
            Color.parseColor("#FF2D2D"),
            Color.parseColor("#5856D6"),
            Color.parseColor("#FF9500"),
            Color.parseColor("#34C759")
        )
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f

        val data = BarData(dataSet)
        data.barWidth = 0.6f

        barChart.data = data
        barChart.animateY(1000)
        barChart.invalidate()
    }
}
